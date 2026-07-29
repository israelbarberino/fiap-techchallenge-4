package br.com.fiap.techchallenge4.adapters.inbound;

import br.com.fiap.techchallenge4.application.port.in.CreateFeedbackInputPort;
import br.com.fiap.techchallenge4.application.usecase.dto.CreateFeedbackCommand;
import br.com.fiap.techchallenge4.application.usecase.dto.CreateFeedbackResult;
import br.com.fiap.techchallenge4.config.ApplicationModule;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Named;

import java.util.Map;

@Named("create-feedback")
public class CreateFeedbackHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final CreateFeedbackInputPort useCase;

    public CreateFeedbackHandler() {
        this(ApplicationModule.createFeedbackUseCase());
    }

    CreateFeedbackHandler(CreateFeedbackInputPort useCase) {
        this.useCase = useCase;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent event, Context context) {
        try {
            if (isHealthCheck(event)) {
                return response(200, toJson(Map.of("status", "ok")));
            }

            CreateFeedbackRequest request = OBJECT_MAPPER.readValue(event.getBody(), CreateFeedbackRequest.class);
            if (request.nota == null) {
                throw new IllegalArgumentException("nota is required");
            }
            CreateFeedbackCommand command = new CreateFeedbackCommand(
                    request.descricao,
                    request.nota
            );

            CreateFeedbackResult result = useCase.execute(command);
            return response(201, toJson(Map.of("feedbackId", result.feedbackId().value().toString())));
        } catch (IllegalArgumentException | JsonProcessingException e) {
            return response(400, toJson(Map.of("message", "invalid request")));
        } catch (Exception e) {
            return response(500, toJson(Map.of("message", "internal error")));
        }
    }

    private APIGatewayV2HTTPResponse response(int statusCode, String body) {
        return APIGatewayV2HTTPResponse.builder()
                .withStatusCode(statusCode)
                .withHeaders(Map.of("Content-Type", "application/json"))
                .withBody(body)
                .build();
    }

    private String toJson(Object payload) {
        try {
            return OBJECT_MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("cannot serialize response");
        }
    }

    private boolean isHealthCheck(APIGatewayV2HTTPEvent event) {
        if (event == null || event.getRequestContext() == null || event.getRequestContext().getHttp() == null) {
            return false;
        }

        String method = event.getRequestContext().getHttp().getMethod();
        String rawPath = event.getRawPath();
        return "GET".equalsIgnoreCase(method) && "/healthcheck".equals(rawPath);
    }

    private static final class CreateFeedbackRequest {
        public String descricao;
        public Integer nota;
    }
}