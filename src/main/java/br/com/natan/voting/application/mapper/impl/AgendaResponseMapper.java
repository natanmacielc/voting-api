package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.application.mapper.Mapper;
import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.presentation.dto.AgendaResponseDTO;

public class AgendaResponseMapper implements Mapper<Agenda, AgendaResponseDTO> {
    @Override
    public AgendaResponseDTO map(Agenda input) {
        return AgendaResponseDTO.builder()
                .id(input.getId())
                .name(input.getName())
                .description(input.getDescription())
                .isActive(input.getIsActive())
                .createdAt(input.getCreatedAt())
                .build();
    }
}
