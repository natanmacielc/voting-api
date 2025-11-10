package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.application.mapper.Mapper;
import br.com.natan.voting.domain.model.Vote;
import br.com.natan.voting.presentation.dto.VoteRequestDTO;

import java.time.LocalDateTime;

public class VoteRequestMapper implements Mapper<VoteRequestDTO, Vote> {
    @Override
    public Vote map(VoteRequestDTO input) {
        return Vote.builder()
                .associateId(input.getAssociateId())
                .vote(input.getVote())
                .createdAt(LocalDateTime.now())
                .build();
    }
}
