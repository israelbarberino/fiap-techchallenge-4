package br.com.fiap.techchallenge4.application.usecase;

import br.com.fiap.techchallenge4.application.port.in.GenerateWeeklyReportInputPort;
import br.com.fiap.techchallenge4.application.port.out.FeedbackRepositoryPort;
import br.com.fiap.techchallenge4.application.port.out.WeeklyReportPort;
import br.com.fiap.techchallenge4.application.usecase.dto.GenerateWeeklyReportCommand;
import br.com.fiap.techchallenge4.application.usecase.dto.GenerateWeeklyReportResult;
import br.com.fiap.techchallenge4.application.usecase.dto.WeeklyReport;
import br.com.fiap.techchallenge4.domain.model.Feedback;
import br.com.fiap.techchallenge4.domain.model.Urgency;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class GenerateWeeklyReportUseCase implements GenerateWeeklyReportInputPort {

    private final FeedbackRepositoryPort feedbackRepository;
    private final WeeklyReportPort weeklyReportPort;

    public GenerateWeeklyReportUseCase(FeedbackRepositoryPort feedbackRepository, WeeklyReportPort weeklyReportPort) {
        this.feedbackRepository = Objects.requireNonNull(feedbackRepository, "feedbackRepository is required");
        this.weeklyReportPort = Objects.requireNonNull(weeklyReportPort, "weeklyReportPort is required");
    }

    @Override
    public GenerateWeeklyReportResult execute(GenerateWeeklyReportCommand command) {
        Objects.requireNonNull(command, "command is required");

        List<Feedback> feedbacks = feedbackRepository.findBetween(command.periodStartInclusive(), command.periodEndExclusive());

        long critica = countByUrgency(feedbacks, Urgency.CRITICA);
        long media = countByUrgency(feedbacks, Urgency.MEDIA);
        long baixa = countByUrgency(feedbacks, Urgency.BAIXA);
        long minima = countByUrgency(feedbacks, Urgency.MINIMA);
        List<Feedback> orderedFeedbacks = feedbacks.stream()
            .sorted(java.util.Comparator.comparing(Feedback::createdAt))
            .toList();
        Map<java.time.LocalDate, Long> quantitiesByDay = new TreeMap<>();
        orderedFeedbacks.forEach(feedback -> quantitiesByDay.merge(
            feedback.createdAt().atZone(ZoneOffset.UTC).toLocalDate(), 1L, Long::sum));

        WeeklyReport report = new WeeklyReport(
                command.periodStartInclusive(),
                command.periodEndExclusive(),
                feedbacks.size(),
                critica,
                media,
                baixa,
                minima,
                orderedFeedbacks,
                Map.copyOf(quantitiesByDay)
        );

        weeklyReportPort.publish(report);

        return new GenerateWeeklyReportResult(report);
    }

    private long countByUrgency(List<Feedback> feedbacks, Urgency urgency) {
        return feedbacks.stream().filter(feedback -> feedback.urgency() == urgency).count();
    }
}