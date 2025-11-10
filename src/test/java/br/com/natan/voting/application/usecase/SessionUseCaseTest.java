package br.com.natan.voting.application.usecase;

import br.com.natan.voting.domain.exception.BusinessException;
import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.infrastructure.messaging.VotingResultProducer;
import br.com.natan.voting.infrastructure.repository.AgendaRepository;
import br.com.natan.voting.infrastructure.repository.SessionRepository;
import br.com.natan.voting.infrastructure.repository.VoteRepository;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionUseCaseTest {
    @InjectMocks
    private SessionUseCase sessionUseCase;
    @Mock
    private SessionRepository sessionRepository;
    @Mock
    private AgendaRepository agendaRepository;
    @Mock
    private VoteRepository voteRepository;
    @Mock
    private VotingResultProducer votingResultProducer;

    @Test
    void givenSessionCreationRequest__whenRequestIsValid__thenCreateSession() {
        final SessionRequestDTO sessionRequestDTO = new SessionRequestDTO();
        sessionRequestDTO.setDurationInS(1L);
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(Agenda.builder()
                        .id(1L)
                        .name("test")
                        .isActive(true)
                        .createdAt(LocalDateTime.now())
                        .description("test")
                        .build())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(Agenda.builder().isActive(true).build()));
        when(sessionRepository.saveAndFlush(any())).thenReturn(session);
        assertNotNull(sessionUseCase.create(1L, sessionRequestDTO));
    }

    @Test
    void givenSessionCreationRequest__whenRequestIsInvalid__thenThrowBusinessException() {
        final SessionRequestDTO sessionRequestDTO = new SessionRequestDTO();
        sessionRequestDTO.setDurationInS(1L);
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(Agenda.builder().isActive(false).build()));
        assertThrows(BusinessException.class, () -> sessionUseCase.create(1L, sessionRequestDTO));
    }

    @Test
    void givenSessionFinishRequest__whenRequestIsValid__thenFinishSession() {
        final Agenda agenda = Agenda.builder().isActive(true).id(1L).build();
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(agenda)
                .isActive(true)
                .createdAt(LocalDateTime.now().minusMinutes(1L))
                .votes(List.of())
                .build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(agenda));
        when(voteRepository.countVotesBySessionAndVote(any(), any())).thenReturn(1L);
        when(sessionRepository.save(any())).thenReturn(session);
        when(agendaRepository.save(any())).thenReturn(agenda);
        doNothing().when(votingResultProducer).send(anyString());
        assertNotNull(sessionUseCase.finish(1L, 1L));
    }

    @Test
    void givenSessionFinishRequest__whenSessionNotFinished__thenThrowBusinessException() {
        final Agenda agenda = Agenda.builder().id(1L).isActive(true).build();
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(agenda)
                .isActive(true)
                .createdAt(LocalDateTime.now().plusMinutes(1L))
                .votes(List.of())
                .build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(agenda));
        assertThrows(BusinessException.class, () -> sessionUseCase.finish(1L, 1L));
    }

    @Test
    void givenSessionFinishRequest__whenSessionMismatch__thenThrowBusinessException() {
        final Agenda agenda = Agenda.builder().id(2L).isActive(true).build();
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(Agenda.builder().id(1L).isActive(true).build())
                .isActive(true)
                .createdAt(LocalDateTime.now().plusMinutes(1L))
                .votes(List.of())
                .build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(agenda));
        assertThrows(BusinessException.class, () -> sessionUseCase.finish(3L, 1L));
    }

    @Test
    void givenSessionFinishRequest__whenSessionNotActive__thenThrowBusinessException() {
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(Agenda.builder()
                        .id(1L)
                        .name("test")
                        .isActive(false)
                        .createdAt(LocalDateTime.now())
                        .description("test")
                        .build())
                .isActive(false)
                .createdAt(LocalDateTime.now().plusMinutes(1L))
                .votes(List.of())
                .build();
        final Agenda agenda = Agenda.builder().isActive(true).build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(agenda));
        assertThrows(BusinessException.class, () -> sessionUseCase.finish(1L, 1L));
    }

    @Test
    void givenSessionFinishRequest__whenAgendaNotActive__thenThrowBusinessException() {
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(Agenda.builder()
                        .id(1L)
                        .name("test")
                        .isActive(false)
                        .createdAt(LocalDateTime.now())
                        .description("test")
                        .build())
                .isActive(true)
                .createdAt(LocalDateTime.now().plusMinutes(1L))
                .votes(List.of())
                .build();
        final Agenda agenda = Agenda.builder().isActive(false).build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(agenda));
        assertThrows(BusinessException.class, () -> sessionUseCase.finish(1L, 1L));
    }

    @Test
    void givenSessionFinishRequest__whenJsonIsInvalid__thenThrowRuntimeException() {
        ReflectionTestUtils.setField(sessionUseCase, "mapper", new ObjectMapper());
        final Agenda agenda = Agenda.builder().isActive(true).id(1L).build();
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(agenda)
                .isActive(true)
                .createdAt(LocalDateTime.now().minusMinutes(1L))
                .votes(List.of())
                .build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.of(agenda));
        when(voteRepository.countVotesBySessionAndVote(any(), any())).thenReturn(1L);
        when(sessionRepository.save(any())).thenReturn(session);
        when(agendaRepository.save(any())).thenReturn(agenda);
        assertThrows(RuntimeException.class, () -> sessionUseCase.finish(1L, 1L));
    }
}