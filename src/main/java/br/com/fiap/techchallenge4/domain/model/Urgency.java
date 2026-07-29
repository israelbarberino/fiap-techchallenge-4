package br.com.fiap.techchallenge4.domain.model;

public enum Urgency {
    CRITICA,
    MEDIA,
    BAIXA,
    MINIMA;

    @Deprecated public static final Urgency LOW = MINIMA;
    @Deprecated public static final Urgency MEDIUM = BAIXA;
    @Deprecated public static final Urgency HIGH = MEDIA;
    @Deprecated public static final Urgency CRITICAL = CRITICA;

    public static Urgency fromScore(int score) {
        if (score <= 5) {
            return CRITICA;
        }
        if (score <= 7) {
            return MEDIA;
        }
        if (score <= 9) {
            return BAIXA;
        }
        return MINIMA;
    }

    public int representativeScore() {
        return switch (this) {
            case CRITICA -> 5;
            case MEDIA -> 7;
            case BAIXA -> 9;
            case MINIMA -> 10;
        };
    }
}