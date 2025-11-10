package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.application.mapper.Mapper;
import br.com.natan.voting.domain.model.Vote;
import br.com.natan.voting.presentation.dto.VoteResponseDTO;

public class VoteResponseMapper implements Mapper<Vote, VoteResponseDTO> {
    @Override
    public VoteResponseDTO map(Vote input) {
        return VoteResponseDTO.builder()
                .id(input.getId())
                .associateId(input.getAssociateId())
                .vote(input.getVote())
                .createdAt(input.getCreatedAt())
                .build();
    }
}
