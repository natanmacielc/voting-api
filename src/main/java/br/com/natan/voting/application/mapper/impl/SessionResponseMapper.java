package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.application.mapper.Mapper;
import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.presentation.dto.AgendaResponseDTO;
import br.com.natan.voting.presentation.dto.SessionResponseDTO;

public class SessionResponseMapper implements Mapper<Session, SessionResponseDTO> {
    @Override
    public SessionResponseDTO map(Session input) {
        return SessionResponseDTO.builder()
                .id(input.getId())
                .duration(input.getDuration())
                .agenda(AgendaResponseDTO.builder()
                        .id(input.getAgenda().getId())
                        .name(input.getAgenda().getName())
                        .isActive(input.getAgenda().getIsActive())
                        .createdAt(input.getAgenda().getCreatedAt())
                        .description(input.getAgenda().getDescription())
                        .build())
                .isActive(input.getIsActive())
                .createdAt(input.getCreatedAt())
                .build();
    }
}
