package br.com.fiap.techchallenge4.adapters.outbound;

import br.com.fiap.techchallenge4.application.port.out.WeeklyReportPort;
import br.com.fiap.techchallenge4.application.usecase.dto.WeeklyReport;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class SesWeeklyReportAdapter implements WeeklyReportPort {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm 'BRT'")
            .withZone(ZoneId.of("America/Sao_Paulo"));

    private final SesClient sesClient;
    private final String sourceEmail;
    private final String targetEmail;

    public SesWeeklyReportAdapter() {
        this(
            SesClient.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build(),
                System.getenv().getOrDefault("SES_FROM", "no-reply@example.com"),
                System.getenv().getOrDefault("SES_TO", "reports@example.com")
        );
    }

    public SesWeeklyReportAdapter(SesClient sesClient, String sourceEmail, String targetEmail) {
        this.sesClient = sesClient;
        this.sourceEmail = sourceEmail;
        this.targetEmail = targetEmail;
    }

    @Override
    public void publish(WeeklyReport report) {
        String subject = "Relatório semanal de avaliações";
        StringBuilder body = new StringBuilder("Período: ")
            .append(DATE_FORMATTER.format(report.periodStartInclusive()))
            .append(" até ")
            .append(DATE_FORMATTER.format(report.periodEndExclusive()))
            .append("\n\nAvaliações:\n");

        if (report.feedbacks().isEmpty()) {
            body.append("Nenhuma avaliação recebida no período.\n");
        } else {
            report.feedbacks().forEach(feedback -> body
                .append("- Descrição: ").append(feedback.content().value()).append("\n")
                .append("  Urgência: Nota ").append(feedback.score()).append(" - ")
                .append(feedback.urgency().name()).append("\n")
                .append("  Data de envio: ").append(DATE_FORMATTER.format(feedback.createdAt())).append("\n"));
        }

        body.append("\nQuantidade de avaliações por dia:\n");
        if (report.quantitiesByDay().isEmpty()) {
            body.append("- Nenhuma avaliação\n");
        } else {
            report.quantitiesByDay().forEach((day, quantity) -> body
                .append("- ").append(day).append(": ").append(quantity).append("\n"));
        }

        body.append("\nQuantidade de avaliações por urgência:\n")
            .append("- CRITICA: ").append(report.critica()).append("\n")
            .append("- MEDIA: ").append(report.media()).append("\n")
            .append("- BAIXA: ").append(report.baixa()).append("\n")
            .append("- MINIMA: ").append(report.minima()).append("\n")
            .append("Total: ").append(report.total());

        sendEmail(subject, body.toString());
    }

    private void sendEmail(String subject, String bodyText) {
        SendEmailRequest request = SendEmailRequest.builder()
                .source(sourceEmail)
                .destination(Destination.builder().toAddresses(targetEmail).build())
                .message(Message.builder()
                        .subject(Content.builder().data(subject).build())
                        .body(Body.builder().text(Content.builder().data(bodyText).build()).build())
                        .build())
                .build();

        sesClient.sendEmail(request);
    }
}