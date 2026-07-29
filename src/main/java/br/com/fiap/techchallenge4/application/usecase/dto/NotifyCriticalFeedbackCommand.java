package br.com.fiap.techchallenge4.application.usecase.dto;

import br.com.fiap.techchallenge4.domain.model.Urgency;
import br.com.fiap.techchallenge4.domain.valueobject.FeedbackId;

import java.time.Instant;
import java.util.Objects;

public record NotifyCriticalFeedbackCommand(FeedbackId feedbackId, String description, int score, Urgency urgency, Instant createdAt) {
    public NotifyCriticalFeedbackCommand {
        Objects.requireNonNull(feedbackId, "feedbackId is required");
        Objects.requireNonNull(description, "description is required");
        if (score < 0 || score > 10) {
            throw new IllegalArgumentException("score must be between 0 and 10");
        }
        Objects.requireNonNull(urgency, "urgency is required");
        Objects.requireNonNull(createdAt, "createdAt is required");
    }

    @Deprecated
    public NotifyCriticalFeedbackCommand(FeedbackId feedbackId, String content, Urgency urgency, Instant createdAt) {
        this(feedbackId, content, Objects.requireNonNull(urgency, "urgency is required").representativeScore(), urgency, createdAt);
    }

    @Deprecated
    public String content() {
        return description;
    }
}