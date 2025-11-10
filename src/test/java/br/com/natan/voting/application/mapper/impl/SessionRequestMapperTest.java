package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionRequestMapperTest {
    private final SessionRequestMapper sessionRequestMapper = new SessionRequestMapper();

    @Test
    void givenInput__thenMapToExpectedOutput() {
        final SessionRequestDTO sessionRequestDTO = new SessionRequestDTO();
        sessionRequestDTO.setDurationInS(1L);
        assertNotNull(sessionRequestMapper.map(sessionRequestDTO));
    }

    @Test
    void givenInputZeroDuration__thenMapToExpectedOutput() {
        final SessionRequestDTO sessionRequestDTO = new SessionRequestDTO();
        sessionRequestDTO.setDurationInS(0L);
        assertNotNull(sessionRequestMapper.map(sessionRequestDTO));
    }

    @Test
    void givenNullInput__thenMapToExpectedOutput() {
        assertNotNull(sessionRequestMapper.map(null));
    }
}