package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.domain.model.Session;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SessionResponseMapperTest {
    private final SessionResponseMapper mapper = new SessionResponseMapper();

    @Test
    void givenInput__thenMapToExpectedOutput() {
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(Agenda.builder()
                        .id(1L)
                        .name("test")
                        .isActive(true)
                        .createdAt(LocalDateTime.now())
                        .description("test")
                        .build())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
        assertNotNull(mapper.map(session));
    }
}