package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.domain.model.Agenda;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AgendaResponseMapperTest {
    private final AgendaResponseMapper agendaResponseMapper = new AgendaResponseMapper();

    @Test
    void givenInput__thenMapToExpectedOutput() {
        final Agenda agenda = Agenda.builder()
                .id(1L)
                .name("Test")
                .description("Test")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
        assertNotNull(agendaResponseMapper.map(agenda));
    }
}