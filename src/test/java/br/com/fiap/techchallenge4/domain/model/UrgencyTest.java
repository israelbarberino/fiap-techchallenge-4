package br.com.fiap.techchallenge4.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UrgencyTest {

    @Test
    void exposesExpectedValues() {
        assertEquals(4, Urgency.values().length);
        assertEquals(Urgency.CRITICA, Urgency.valueOf("CRITICA"));
        assertEquals(Urgency.CRITICA, Urgency.fromScore(5));
        assertEquals(Urgency.MEDIA, Urgency.fromScore(6));
        assertEquals(Urgency.BAIXA, Urgency.fromScore(8));
        assertEquals(Urgency.MINIMA, Urgency.fromScore(10));
    }
}
