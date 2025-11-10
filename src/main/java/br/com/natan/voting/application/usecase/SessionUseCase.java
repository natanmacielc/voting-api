package br.com.natan.voting.application.usecase;

import br.com.natan.voting.application.mapper.impl.SessionRequestMapper;
import br.com.natan.voting.application.mapper.impl.SessionResponseMapper;
import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.infrastructure.repository.AgendaRepository;
import br.com.natan.voting.infrastructure.repository.SessionRepository;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import br.com.natan.voting.presentation.dto.SessionResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SessionUseCase {
    private final SessionRepository sessionRepository;
    private final AgendaRepository agendaRepository;
    private final SessionRequestMapper sessionRequestMapper = new SessionRequestMapper();
    private final SessionResponseMapper sessionResponseMapper = new SessionResponseMapper();

    public SessionResponseDTO create(Long agendaId, SessionRequestDTO sessionRequest) {
        final Session session = sessionRequestMapper.map(sessionRequest);
        final Agenda agenda = agendaRepository.findById(agendaId).orElseThrow(() -> new EntityNotFoundException("Agenda with id " + agendaId + " not found" ));
        session.setAgenda(agenda);
        return sessionResponseMapper.map(sessionRepository.saveAndFlush(session));
    }
}
