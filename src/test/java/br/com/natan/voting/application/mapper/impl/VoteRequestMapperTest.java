package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.presentation.dto.VoteRequestDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VoteRequestMapperTest {
    private final VoteRequestMapper voteRequestMapper = new VoteRequestMapper();

    @Test
    void givenInput__thenMapToExpectedOutput() {
        final VoteRequestDTO voteRequestDTO = new VoteRequestDTO();
        voteRequestDTO.setVote(true);
        voteRequestDTO.setAssociateId("test");
        assertNotNull(voteRequestMapper.map(voteRequestDTO));
    }
}