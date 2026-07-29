package br.com.fiap.techchallenge4.application.usecase.dto;

import br.com.fiap.techchallenge4.domain.model.Urgency;

import java.util.Objects;

public record CreateFeedbackCommand(String description, int score) {
    public CreateFeedbackCommand {
        Objects.requireNonNull(description, "description is required");
        if (score < 0 || score > 10) {
            throw new IllegalArgumentException("score must be between 0 and 10");
        }
    }

    @Deprecated
    public CreateFeedbackCommand(String content, Urgency urgency) {
        this(content, Objects.requireNonNull(urgency, "urgency is required").representativeScore());
    }

    @Deprecated
    public String content() {
        return description;
    }

    @Deprecated
    public Urgency urgency() {
        return Urgency.fromScore(score);
    }
}