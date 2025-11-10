package br.com.natan.voting.application.usecase;

import br.com.natan.voting.application.mapper.impl.VoteRequestMapper;
import br.com.natan.voting.application.mapper.impl.VoteResponseMapper;
import br.com.natan.voting.domain.exception.BusinessException;
import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.domain.model.Vote;
import br.com.natan.voting.infrastructure.repository.SessionRepository;
import br.com.natan.voting.infrastructure.repository.VoteRepository;
import br.com.natan.voting.presentation.dto.VoteRequestDTO;
import br.com.natan.voting.presentation.dto.VoteResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VoteUseCase {
    private final VoteRepository voteRepository;
    private final SessionRepository sessionRepository;
    private final VoteRequestMapper voteRequestMapper = new VoteRequestMapper();
    private final VoteResponseMapper voteResponseMapper = new VoteResponseMapper();

    public VoteResponseDTO create(Long sessionId, VoteRequestDTO voteRequest) {
        final Vote vote = voteRequestMapper.map(voteRequest);
        final Session session = sessionRepository.findById(sessionId).orElseThrow(() -> new EntityNotFoundException("Session with id " + sessionId + " not found"));
        vote.setSession(session);
        throwExceptionIfVoteAlreadyVoted(vote.getAssociateId(), session);
        return voteResponseMapper.map(voteRepository.saveAndFlush(vote));
    }

    private void throwExceptionIfVoteAlreadyVoted(String associateId, Session session) {
        final Optional<Vote> optionalVote = voteRepository.findVoteBySessionAndAssociateId(session, associateId);
        if (optionalVote.isPresent()) {
            throw new BusinessException("Member has already voted.");
        }
    }
}
