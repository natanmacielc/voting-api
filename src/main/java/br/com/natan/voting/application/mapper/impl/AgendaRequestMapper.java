package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.application.mapper.Mapper;
import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.presentation.dto.AgendaRequestDTO;

import java.time.LocalDateTime;

public class AgendaRequestMapper implements Mapper<AgendaRequestDTO, Agenda> {
    @Override
    public Agenda map(AgendaRequestDTO input) {
        return Agenda.builder()
                .name(input.getName())
                .description(input.getDescription())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
