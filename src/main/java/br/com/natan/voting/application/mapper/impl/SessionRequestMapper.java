package br.com.natan.voting.application.mapper.impl;

import br.com.natan.voting.application.mapper.Mapper;
import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;

import java.time.LocalDateTime;
import java.util.Objects;

public class SessionRequestMapper implements Mapper<SessionRequestDTO, Session> {
    private static final Long DEFAULT_DURATION = 60L;
    @Override
    public Session map(SessionRequestDTO input) {
        final Long duration = Objects.nonNull(input) && input.getDurationInS() > 0 ?
                input.getDurationInS() : DEFAULT_DURATION;
        return Session.builder()
                .duration(duration)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
