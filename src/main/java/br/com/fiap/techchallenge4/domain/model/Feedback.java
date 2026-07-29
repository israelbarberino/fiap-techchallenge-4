package br.com.fiap.techchallenge4.domain.model;

import br.com.fiap.techchallenge4.domain.valueobject.FeedbackContent;
import br.com.fiap.techchallenge4.domain.valueobject.FeedbackId;

import java.time.Instant;
import java.util.Objects;

public final class Feedback {

    private final FeedbackId id;
    private final FeedbackContent content;
    private final int score;
    private final Urgency urgency;
    private final Instant createdAt;

    private Feedback(FeedbackId id, FeedbackContent content, int score, Urgency urgency, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.content = Objects.requireNonNull(content, "content is required");
        validateScore(score);
        this.score = score;
        this.urgency = Objects.requireNonNull(urgency, "urgency is required");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
    }

    public static Feedback create(FeedbackContent content, int score) {
        return new Feedback(FeedbackId.newId(), content, score, Urgency.fromScore(score), Instant.now());
    }

    @Deprecated
    public static Feedback create(FeedbackContent content, Urgency urgency) {
        return new Feedback(FeedbackId.newId(), content, urgency.representativeScore(), urgency, Instant.now());
    }

    public static Feedback restore(FeedbackId id, FeedbackContent content, int score, Urgency urgency, Instant createdAt) {
        return new Feedback(id, content, score, urgency, createdAt);
    }

    @Deprecated
    public static Feedback restore(FeedbackId id, FeedbackContent content, Urgency urgency, Instant createdAt) {
        return new Feedback(id, content, urgency.representativeScore(), urgency, createdAt);
    }

    public FeedbackId id() {
        return id;
    }

    public FeedbackContent content() {
        return content;
    }

    public int score() {
        return score;
    }

    public Urgency urgency() {
        return urgency;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public boolean isCritical() {
        return Urgency.CRITICA.equals(urgency);
    }

    private static void validateScore(int score) {
        if (score < 0 || score > 10) {
            throw new IllegalArgumentException("score must be between 0 and 10");
        }
    }
}