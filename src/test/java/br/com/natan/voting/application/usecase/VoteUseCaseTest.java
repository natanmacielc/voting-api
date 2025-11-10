package br.com.natan.voting.application.usecase;

import br.com.natan.voting.domain.exception.BusinessException;
import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.domain.model.Vote;
import br.com.natan.voting.infrastructure.repository.SessionRepository;
import br.com.natan.voting.infrastructure.repository.VoteRepository;
import br.com.natan.voting.presentation.dto.VoteRequestDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoteUseCaseTest {
    @InjectMocks
    private VoteUseCase voteUseCase;
    @Mock
    private VoteRepository voteRepository;
    @Mock
    private SessionRepository sessionRepository;

    @Test
    void givenVoteRequest__whenVoteIsValid__thenCreateVote() {
        final VoteRequestDTO voteRequestDTO = new VoteRequestDTO();
        voteRequestDTO.setAssociateId("123");
        voteRequestDTO.setVote(true);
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
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(voteRepository.findVoteBySessionAndAssociateId(any(), any())).thenReturn(Optional.empty());
        when(voteRepository.saveAndFlush(any())).thenReturn(new Vote());
        assertNotNull(voteUseCase.create(1L, 1L, voteRequestDTO));
    }

    @Test
    void givenVoteRequest__whenSessionNotActive__thenThrowBusinessException() {
        final VoteRequestDTO voteRequestDTO = new VoteRequestDTO();
        voteRequestDTO.setAssociateId("123");
        voteRequestDTO.setVote(true);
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
                .createdAt(LocalDateTime.now())
                .build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        assertThrows(BusinessException.class, () -> voteUseCase.create(1L, 1L, voteRequestDTO));
    }

    @Test
    void givenVoteRequest__whenAgendaNotActive__thenThrowBusinessException() {
        final VoteRequestDTO voteRequestDTO = new VoteRequestDTO();
        voteRequestDTO.setAssociateId("123");
        voteRequestDTO.setVote(true);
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
                .createdAt(LocalDateTime.now())
                .build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        assertThrows(BusinessException.class, () -> voteUseCase.create(1L, 1L, voteRequestDTO));
    }

    @Test
    void givenVoteRequest__whenSessionExpired__thenThrowBusinessException() {
        final VoteRequestDTO voteRequestDTO = new VoteRequestDTO();
        voteRequestDTO.setAssociateId("123");
        voteRequestDTO.setVote(true);
        final Session session = Session.builder()
                .id(1L)
                .duration(1L)
                .agenda(Agenda.builder()
                        .id(1L)
                        .name("test")
                        .isActive(true)
                        .createdAt(LocalDateTime.now().minusMinutes(1))
                        .description("test")
                        .build())
                .isActive(true)
                .createdAt(LocalDateTime.now().minusMinutes(1))
                .build();
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        assertThrows(BusinessException.class, () -> voteUseCase.create(1L, 1L, voteRequestDTO));
    }

    @Test
    void givenVoteRequest__whenAssociateAlreadyVoted__thenThrowBusinessException() {
        final VoteRequestDTO voteRequestDTO = new VoteRequestDTO();
        voteRequestDTO.setAssociateId("123");
        voteRequestDTO.setVote(true);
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
        when(sessionRepository.findById(anyLong())).thenReturn(Optional.of(session));
        when(voteRepository.findVoteBySessionAndAssociateId(any(), any())).thenReturn(Optional.of(new Vote()));
        assertThrows(BusinessException.class, () -> voteUseCase.create(1L, 1L, voteRequestDTO));
    }
}