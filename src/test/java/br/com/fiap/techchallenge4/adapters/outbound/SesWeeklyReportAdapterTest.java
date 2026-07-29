package br.com.fiap.techchallenge4.adapters.outbound;

import br.com.fiap.techchallenge4.application.usecase.dto.WeeklyReport;
import br.com.fiap.techchallenge4.domain.model.Feedback;
import br.com.fiap.techchallenge4.domain.model.Urgency;
import br.com.fiap.techchallenge4.domain.valueobject.FeedbackContent;
import br.com.fiap.techchallenge4.domain.valueobject.FeedbackId;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;
import software.amazon.awssdk.services.ses.model.SendEmailResponse;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SesWeeklyReportAdapterTest {

    @Test
    void sendsWeeklyReportEmail() {
        SesClient sesClient = mock(SesClient.class);
        when(sesClient.sendEmail(any(SendEmailRequest.class))).thenReturn(mock(SendEmailResponse.class));
        SesWeeklyReportAdapter adapter = new SesWeeklyReportAdapter(sesClient, "from@example.com", "to@example.com");
        WeeklyReport report = new WeeklyReport(
                Instant.parse("2026-07-04T00:00:00Z"),
                Instant.parse("2026-07-11T00:00:00Z"),
                5,
                1,
                1,
                2,
                1,
                List.of(Feedback.restore(new FeedbackId(java.util.UUID.fromString("123e4567-e89b-12d3-a456-426614174000")), new FeedbackContent("Atendimento lento"), 4, Urgency.CRITICA, Instant.parse("2026-07-10T10:00:00Z"))),
                Map.of(LocalDate.parse("2026-07-10"), 1L)
        );

        adapter.publish(report);

        var captor = org.mockito.ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(sesClient).sendEmail(captor.capture());
        assertTrue(captor.getValue().message().subject().data().contains("Relatório semanal"));
        assertTrue(captor.getValue().message().body().text().data().contains("Atendimento lento"));
        assertTrue(captor.getValue().message().body().text().data().contains("CRITICA: 1"));
        assertTrue(captor.getValue().message().body().text().data().contains("2026-07-10: 1"));
    }
}
