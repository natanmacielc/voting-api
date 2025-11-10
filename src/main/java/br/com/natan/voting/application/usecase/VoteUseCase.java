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

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Caso de uso responsável pelo registro de votos em uma sessão de votação.
 * <p>
 * Encapsula as regras de negócio para validação do voto, incluindo:
 * <ul>
 *   <li>Verificação de sessão e pauta ativas;</li>
 *   <li>Compatibilidade entre agenda informada e a agenda da sessão;</li>
 *   <li>Checagem de expiração da sessão com base em sua duração;</li>
 *   <li>Garantia de que o associado ainda não votou na sessão.</li>
 * </ul>
 * Ao final, o voto é persistido e mapeado para {@link VoteResponseDTO}.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class VoteUseCase {
    private final VoteRepository voteRepository;
    private final SessionRepository sessionRepository;
    private final VoteRequestMapper voteRequestMapper = new VoteRequestMapper();
    private final VoteResponseMapper voteResponseMapper = new VoteResponseMapper();

    /**
     * Cria um voto para a sessão e agenda informadas após executar todas as validações de negócio.
     *
     * @param agendaId    identificador da pauta à qual a sessão pertence.
     * @param sessionId   identificador da sessão de votação.
     * @param voteRequest payload com os dados do voto (ex.: {@code associateId}, {@code vote}).
     * @return DTO do voto persistido.
     * @throws EntityNotFoundException se a sessão {@code sessionId} não existir.
     * @throws BusinessException       se a sessão ou a pauta estiverem inativas, se a sessão tiver expirado,
     *                                 se houver incompatibilidade de agenda, ou se o associado já tiver votado.
     */
    public VoteResponseDTO create(Long agendaId, Long sessionId, VoteRequestDTO voteRequest) {
        final Vote vote = voteRequestMapper.map(voteRequest);
        final Session session = sessionRepository.findById(sessionId).orElseThrow(() -> new EntityNotFoundException("Sessão com o id " + sessionId + " não encontrada"));
        vote.setSession(session);
        validateVote(agendaId, vote.getAssociateId(), session);
        return voteResponseMapper.map(voteRepository.saveAndFlush(vote));
    }

    /**
     * Valida as regras de negócio para registro de voto em uma sessão.
     * <p>
     * Regras aplicadas:
     * <ol>
     *   <li>A sessão deve estar ativa;</li>
     *   <li>A pauta da sessão deve estar ativa;</li>
     *   <li>O {@code agendaId} informado deve corresponder ao da sessão;</li>
     *   <li>A sessão não pode estar expirada ({@code createdAt + duration});</li>
     *   <li>O associado não pode ter votado anteriormente nesta sessão.</li>
     * </ol>
     * </p>
     *
     * @param agendaId    identificador de pauta esperado para a sessão.
     * @param associateId identificador do associado que está votando.
     * @param session     sessão alvo do voto.
     * @throws BusinessException quando qualquer uma das validações falhar.
     */
    private void validateVote(Long agendaId, String associateId, Session session) {
        if (!session.getIsActive())  {
            throw new BusinessException("Esta sessão não está ativa");
        }
        if (!session.getAgenda().getIsActive())  {
            throw new BusinessException("Esta pauta não está ativa");
        }
        if (!Objects.equals(agendaId, session.getAgenda().getId()))  {
            throw new BusinessException("Incompatibilidade de sessão e agenda");
        }
        if (LocalDateTime.now().isAfter(session.getCreatedAt().plusSeconds(session.getDuration()))) {
            throw new BusinessException("A duração desta sessão já expirou");
        }
        final Optional<Vote> optionalVote = voteRepository.findVoteBySessionAndAssociateId(session, associateId);
        if (optionalVote.isPresent()) {
            throw new BusinessException("Associado já votou");
        }
    }
}
