package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.domain.model.Vote;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class VoteResponseMapperTest {
    private final VoteResponseMapper voteResponseMapper = new VoteResponseMapper();

    @Test
    void givenInput__thenMapToExpectedOutput() {
        final Vote vote = Vote.builder()
                .id(1L)
                .vote(true)
                .associateId("test")
                .createdAt(LocalDateTime.now())
                .build();
        assertNotNull(voteResponseMapper.map(vote));
    }
}