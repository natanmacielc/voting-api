package br.com.natan.voting.application.usecase;

import br.com.natan.voting.application.mapper.impl.SessionRequestMapper;
import br.com.natan.voting.application.mapper.impl.SessionResponseMapper;
import br.com.natan.voting.domain.exception.BusinessException;
import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.infrastructure.messaging.VotingResultProducer;
import br.com.natan.voting.infrastructure.repository.AgendaRepository;
import br.com.natan.voting.infrastructure.repository.SessionRepository;
import br.com.natan.voting.infrastructure.repository.VoteRepository;
import br.com.natan.voting.presentation.dto.FinishResponseDTO;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import br.com.natan.voting.presentation.dto.SessionResponseDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Caso de uso responsável pelo ciclo de vida de sessões de votação.
 * <p>
 * Fornece operações para criação e encerramento de sessões, aplicando regras de negócio
 * e publicando o resultado final em um tópico Kafka.
 * </p>
 * <ul>
 *   <li><b>create</b>: cria sessão vinculada a uma pauta ativa;</li>
 *   <li><b>finish</b>: encerra a sessão, consolida votos e publica evento de resultado.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class SessionUseCase {
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final SessionRepository sessionRepository;
    private final AgendaRepository agendaRepository;
    private final VoteRepository voteRepository;
    private final VotingResultProducer votingResultProducer;
    private final SessionRequestMapper sessionRequestMapper = new SessionRequestMapper();
    private final SessionResponseMapper sessionResponseMapper = new SessionResponseMapper();

    /**
     * Cria uma nova sessão de votação para a pauta informada.
     *
     * @param agendaId       identificador da pauta à qual a sessão pertencerá.
     * @param sessionRequest dados opcionais de configuração da sessão (ex.: duração em segundos).
     * @return {@link SessionResponseDTO} representando a sessão criada.
     * @throws EntityNotFoundException se a pauta {@code agendaId} não existir.
     * @throws BusinessException       se a pauta estiver inativa.
     */
    public SessionResponseDTO create(Long agendaId, SessionRequestDTO sessionRequest) {
        final Session session = sessionRequestMapper.map(sessionRequest);
        final Agenda agenda = agendaRepository.findById(agendaId).orElseThrow(() -> new EntityNotFoundException("Pauta com o id " + agendaId + " não encontrada"));
        validateCreation(agenda);
        session.setAgenda(agenda);
        return sessionResponseMapper.map(sessionRepository.saveAndFlush(session));
    }

    /**
     * Valida regras para criação de sessão em uma pauta.
     *
     * @param agenda pauta alvo.
     * @throws BusinessException quando a pauta está inativa.
     */
    private void validateCreation(Agenda agenda) {
        if (!agenda.getIsActive()) {
            throw new BusinessException("Esta pauta não está ativa");
        }
    }

    /**
     * Encerra a sessão de votação e consolida o resultado.
     * <p>
     * Ao encerrar, calcula o total de votos, favoráveis e desfavoráveis, desativa sessão e pauta,
     * persiste as alterações e publica o evento de resultado.
     * </p>
     *
     * @param agendaId  identificador da pauta relacionada.
     * @param sessionId identificador da sessão a ser encerrada.
     * @return {@link FinishResponseDTO} com o resumo do encerramento.
     * @throws EntityNotFoundException se a sessão ou a pauta não existirem.
     * @throws BusinessException       se a sessão/pauta estiverem inativas, se houver incompatibilidade entre
     *                                 sessão e pauta, ou se a sessão ainda não tiver atingido o horário de término.
     */
    public FinishResponseDTO finish(Long agendaId, Long sessionId) {
        final Session session = sessionRepository.findById(sessionId).orElseThrow(() -> new EntityNotFoundException("Sessão com o id " + sessionId + " não encontrada"));
        final Agenda agenda = agendaRepository.findById(agendaId).orElseThrow(() -> new EntityNotFoundException("Pauta com o id " + agendaId + " não encontrada"));
        final LocalDateTime finishedAt = session.getCreatedAt().plusSeconds(session.getDuration());
        validateFinish(session, agenda, finishedAt);
        final long totalVotes = session.getVotes().size();
        final long favorableVotes = voteRepository.countVotesBySessionAndVote(session, true);
        session.setIsActive(false);
        agenda.setIsActive(false);
        sessionRepository.save(session);
        agendaRepository.save(agenda);
        final FinishResponseDTO finishResponse = FinishResponseDTO.builder()
                .agenda(agenda.getName())
                .description(agenda.getDescription())
                .finishedAt(finishedAt)
                .totalVotes(totalVotes)
                .favorableVotes(favorableVotes)
                .unfavorableVotes(totalVotes - favorableVotes)
                .build();
        sendResultEvent(finishResponse);
        return finishResponse;
    }

    /**
     * Envia o evento de resultado da votação para o broker de mensagens.
     *
     * @param finishResponse payload de resultado a ser serializado e publicado.
     * @throws RuntimeException se ocorrer erro ao serializar o objeto para JSON.
     */
    private void sendResultEvent(FinishResponseDTO finishResponse) {
        try {
            votingResultProducer.send(mapper.writeValueAsString(finishResponse));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Valida as condições para encerramento de uma sessão.
     * <p>
     * Regras:
     * <ol>
     *   <li>Sessão deve estar ativa;</li>
     *   <li>Pauta deve estar ativa;</li>
     *   <li>Sessão e pauta devem pertencer uma à outra;</li>
     *   <li>Horário atual deve ser igual ou posterior ao {@code finishedAt}.</li>
     * </ol>
     * </p>
     *
     * @param session     sessão a ser encerrada.
     * @param agenda      pauta à qual a sessão pertence.
     * @param finishedAt  instante de término calculado ({@code createdAt + duration}).
     * @throws BusinessException quando qualquer regra é violada.
     */
    private void validateFinish(Session session, Agenda agenda, LocalDateTime finishedAt) {
        if (!session.getIsActive()) {
            throw new BusinessException("Esta sessão não está ativa");
        }
        if (!agenda.getIsActive()) {
            throw new BusinessException("Esta pauta não está ativa");
        }
        if (!Objects.equals(agenda.getId(), session.getAgenda().getId())) {
            throw new BusinessException("Incompatibilidade de sessão e agenda");
        }
        if (LocalDateTime.now().isBefore(finishedAt)) {
            throw new BusinessException("Esta sessão ainda não terminou");
        }
    }
}
