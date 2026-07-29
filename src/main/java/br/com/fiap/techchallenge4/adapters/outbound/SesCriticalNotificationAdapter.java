package br.com.fiap.techchallenge4.adapters.outbound;

import br.com.fiap.techchallenge4.application.port.out.CriticalNotificationPort;
import br.com.fiap.techchallenge4.domain.model.Feedback;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class SesCriticalNotificationAdapter implements CriticalNotificationPort {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm 'BRT'")
            .withZone(ZoneId.of("America/Sao_Paulo"));

    private final SesClient sesClient;
    private final String sourceEmail;
    private final String targetEmail;

    public SesCriticalNotificationAdapter() {
        this(
            SesClient.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build(),
                System.getenv().getOrDefault("SES_FROM", "no-reply@example.com"),
                System.getenv().getOrDefault("SES_TO", "alerts@example.com")
        );
    }

    public SesCriticalNotificationAdapter(SesClient sesClient, String sourceEmail, String targetEmail) {
        this.sesClient = sesClient;
        this.sourceEmail = sourceEmail;
        this.targetEmail = targetEmail;
    }

    @Override
    public void notify(Feedback feedback) {
        String subject = "Alerta de avaliação crítica";
        String body = "Descrição: " + feedback.content().value() + "\n"
            + "Urgência: Nota " + feedback.score() + " - " + feedback.urgency().name() + "\n"
            + "Data de envio: " + DATE_FORMATTER.format(feedback.createdAt());

        sendEmail(subject, body);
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