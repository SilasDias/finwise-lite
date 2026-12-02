package br.com.silas.finwise.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Motor puro de recomendação de cartão de crédito.
 * Cruza o prazo até o fechamento (melhor data de compra) com a saúde do ciclo de recebimento
 * (ex: Salário dia 30 vs Vale dia 15) e o limite disponível do cartão.
 */
public class CardRecommendationEngine {

    private static final Locale PT_BR = Locale.of("pt", "BR");

    public record CycleSnapshot(
            Long id,
            String name,
            int payday,
            BigDecimal cardBudgetLimit
    ) {}

    public record CardSnapshot(
            Long id,
            String name,
            String color,
            BigDecimal creditLimit,
            BigDecimal currentInvoice,
            int closingDay,
            int dueDay,
            boolean active,
            CycleSnapshot cycle
    ) {
        public BigDecimal availableLimit() {
            return creditLimit.subtract(currentInvoice);
        }
    }

    public record CardRecommendation(
            Long cardId,
            String cardName,
            String cardColor,
            long daysUntilClosing,
            BigDecimal availableLimit,
            String cycleName,
            BigDecimal cycleRemainingBudget,
            double score,
            String reason
    ) {}

    public record RecommendationResult(
            Optional<CardRecommendation> bestCard,
            List<CardRecommendation> ranking
    ) {}

    public RecommendationResult recommend(
            List<CardSnapshot> cards,
            BigDecimal purchaseAmount,
            LocalDate referenceDate
    ) {
        BigDecimal targetAmount = purchaseAmount != null && purchaseAmount.compareTo(BigDecimal.ZERO) > 0
                ? purchaseAmount
                : BigDecimal.ZERO;

        // Soma o comprometimento atual de faturas por ciclo de pagamento
        Map<Long, BigDecimal> committedByCycle = cards.stream()
                .filter(CardSnapshot::active)
                .filter(card -> card.cycle() != null)
                .collect(Collectors.groupingBy(
                        card -> card.cycle().id(),
                        Collectors.mapping(
                                CardSnapshot::currentInvoice,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));

        List<CardRecommendation> ranking = cards.stream()
                .filter(CardSnapshot::active)
                .filter(card -> card.availableLimit().compareTo(targetAmount) >= 0)
                .map(card -> evaluateCard(card, targetAmount, referenceDate, committedByCycle))
                .sorted(Comparator.comparingDouble(CardRecommendation::score).reversed())
                .toList();

        Optional<CardRecommendation> best = ranking.isEmpty()
                ? Optional.empty()
                : Optional.of(ranking.getFirst());

        return new RecommendationResult(best, ranking);
    }

    private CardRecommendation evaluateCard(
            CardSnapshot card,
            BigDecimal targetAmount,
            LocalDate referenceDate,
            Map<Long, BigDecimal> committedByCycle
    ) {
        long daysUntilClosing = calculateDaysUntilNextClosing(referenceDate, card.closingDay());

        // Peso 1: Prazo até fechamento (0 a 31 dias -> até 62 pontos)
        double floatScore = daysUntilClosing * 2.0;

        // Peso 2: Saúde do ciclo de recebimento (protege o teto do salário/vale)
        double cycleScore = 0.0;
        String cycleName = null;
        BigDecimal cycleRemainingBudget = null;
        boolean cycleExceeded = false;

        if (card.cycle() != null) {
            CycleSnapshot cycle = card.cycle();
            cycleName = cycle.name();
            BigDecimal currentCycleUsed = committedByCycle.getOrDefault(cycle.id(), BigDecimal.ZERO);
            BigDecimal projectedCycleUsed = currentCycleUsed.add(targetAmount);
            cycleRemainingBudget = cycle.cardBudgetLimit().subtract(projectedCycleUsed);

            if (cycleRemainingBudget.compareTo(BigDecimal.ZERO) >= 0) {
                // Bônus proporcional à folga restante no ciclo (até +25 pontos)
                if (cycle.cardBudgetLimit().compareTo(BigDecimal.ZERO) > 0) {
                    double freeRatio = cycleRemainingBudget
                            .divide(cycle.cardBudgetLimit(), 4, RoundingMode.HALF_UP)
                            .doubleValue();
                    cycleScore = Math.min(25.0, freeRatio * 25.0);
                }
            } else {
                // Penalidade forte se estourar o teto definido para aquele pagamento/vale
                cycleScore = -35.0;
                cycleExceeded = true;
            }
        }

        // Peso 3: Percentual de limite físico livre no cartão (até +13 pontos)
        double limitRatio = card.availableLimit()
                .divide(card.creditLimit(), 4, RoundingMode.HALF_UP)
                .doubleValue();
        double limitScore = limitRatio * 13.0;

        double totalScore = Math.round((floatScore + cycleScore + limitScore) * 100.0) / 100.0;
        String reason = buildReason(daysUntilClosing, cycleName, cycleRemainingBudget, cycleExceeded);

        return new CardRecommendation(
                card.id(),
                card.name(),
                card.color(),
                daysUntilClosing,
                card.availableLimit(),
                cycleName,
                cycleRemainingBudget,
                totalScore,
                reason
        );
    }

    /**
     * Calcula quantos dias faltam para o fechamento da fatura em que uma compra feita hoje cairá.
     * Se hoje já passou do dia de fechamento, a compra entra na fatura do mês seguinte (~30 dias de prazo).
     */
    public long calculateDaysUntilNextClosing(LocalDate referenceDate, int closingDay) {
        LocalDate currentMonthClosing = resolveValidDate(YearMonth.from(referenceDate), closingDay);

        LocalDate targetClosingDate = referenceDate.isAfter(currentMonthClosing)
                ? resolveValidDate(YearMonth.from(referenceDate).plusMonths(1), closingDay)
                : currentMonthClosing;

        return ChronoUnit.DAYS.between(referenceDate, targetClosingDate);
    }

    private LocalDate resolveValidDate(YearMonth yearMonth, int dayOfMonth) {
        int safeDay = Math.min(dayOfMonth, yearMonth.lengthOfMonth());
        return yearMonth.atDay(safeDay);
    }

    private String buildReason(
            long daysUntilClosing,
            String cycleName,
            BigDecimal cycleRemainingBudget,
            boolean cycleExceeded
    ) {
        String closingText = switch ((int) daysUntilClosing) {
            case 0 -> "Fatura fecha hoje (menor prazo).";
            case 1 -> "Fatura fecha amanhã.";
            default -> "Fatura fecha em " + daysUntilClosing + " dias (melhor prazo).";
        };

        if (cycleName == null || cycleRemainingBudget == null) {
            return closingText;
        }

        NumberFormat currency = NumberFormat.getCurrencyInstance(PT_BR);
        if (cycleExceeded) {
            return closingText + " Atenção: ultrapassa o teto do ciclo " + cycleName + ".";
        }
        return closingText + " Ciclo " + cycleName + " ainda tem " + currency.format(cycleRemainingBudget) + " livres.";
    }
}