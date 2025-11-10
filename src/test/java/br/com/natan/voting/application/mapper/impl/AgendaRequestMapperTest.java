package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.presentation.dto.AgendaRequestDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgendaRequestMapperTest {
    private final AgendaRequestMapper agendaRequestMapper = new AgendaRequestMapper();

    @Test
    void givenInput__thenMapToExpectedOutput() {
        final AgendaRequestDTO agendaRequestDTO = new AgendaRequestDTO();
        agendaRequestDTO.setName("Test");
        agendaRequestDTO.setDescription("Test");
        assertNotNull(agendaRequestMapper.map(agendaRequestDTO));
    }
}