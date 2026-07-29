package br.com.fiap.techchallenge4.application.usecase.dto;

import br.com.fiap.techchallenge4.domain.model.Feedback;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record WeeklyReport(
        Instant periodStartInclusive,
        Instant periodEndExclusive,
        long total,
        long critica,
        long media,
        long baixa,
        long minima,
        List<Feedback> feedbacks,
        Map<LocalDate, Long> quantitiesByDay
) {
        @Deprecated
        public WeeklyReport(
                        Instant periodStartInclusive,
                        Instant periodEndExclusive,
                        long total,
                        long low,
                        long medium,
                        long high,
                        long critical
        ) {
                this(periodStartInclusive, periodEndExclusive, total, critical, high, medium, low, List.of(), Map.of());
        }

        @Deprecated public long low() { return minima; }
        @Deprecated public long medium() { return baixa; }
        @Deprecated public long high() { return media; }
        @Deprecated public long critical() { return critica; }
}