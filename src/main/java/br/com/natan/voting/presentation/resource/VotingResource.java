package br.com.natan.voting.presentation.resource;

import br.com.natan.voting.application.usecase.AgendaUseCase;
import br.com.natan.voting.application.usecase.SessionUseCase;
import br.com.natan.voting.application.usecase.VoteUseCase;
import br.com.natan.voting.presentation.dto.AgendaRequestDTO;
import br.com.natan.voting.presentation.dto.AgendaResponseDTO;
import br.com.natan.voting.presentation.dto.FinishResponseDTO;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import br.com.natan.voting.presentation.dto.SessionResponseDTO;
import br.com.natan.voting.presentation.dto.VoteRequestDTO;
import br.com.natan.voting.presentation.dto.VoteResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

/**
 * Recurso REST responsável por expor operações do fluxo de votação.
 * <p>
 * Endpoints baseados em {@code /v1/voting} permitem:
 * <ul>
 *   <li>Criação de pauta (agenda)</li>
 *   <li>Abertura de sessão de votação para uma pauta</li>
 *   <li>Encerramento de sessão de votação</li>
 *   <li>Registro de voto em uma sessão</li>
 * </ul>
 * Todos os métodos retornam {@link ResponseEntity} com o DTO correspondente e códigos HTTP apropriados.
 */
@RestController
@RequestMapping("/v1/voting")
@RequiredArgsConstructor
public class VotingResource {
    private final AgendaUseCase agendaUseCase;
    private final SessionUseCase sessionUseCase;
    private final VoteUseCase voteUseCase;

    /**
     * Cria uma nova pauta (agenda) de votação.
     *
     * <p><strong>HTTP</strong>: {@code POST /v1/voting}</p>
     *
     * @param agendaRequest payload com dados da pauta a ser criada; validado por {@link jakarta.validation.Valid}.
     * @return {@link ResponseEntity} contendo {@link AgendaResponseDTO} e status {@code 201 Created}.
     */
    @PostMapping
    public ResponseEntity<AgendaResponseDTO> createAgenda(@Valid @RequestBody AgendaRequestDTO agendaRequest) {
        return new ResponseEntity<>(agendaUseCase.create(agendaRequest), CREATED);
    }

    /**
     * Abre uma sessão de votação para a pauta informada.
     *
     * <p><strong>HTTP</strong>: {@code POST /v1/voting/{agendaId}/session}</p>
     *
     * @param sessionRequest payload opcional com configurações da sessão (ex.: duração em segundos); pode ser {@code null}.
     * @param agendaId identificador da pauta à qual a sessão pertencerá.
     * @return {@link ResponseEntity} contendo {@link SessionResponseDTO} e status {@code 201 Created}.
     */
    @PostMapping("/{agendaId}/session")
    public ResponseEntity<SessionResponseDTO> createSession(
            @Valid @RequestBody(required = false) SessionRequestDTO sessionRequest,
            @PathVariable Long agendaId
    ) {
        return new ResponseEntity<>(sessionUseCase.create(agendaId, sessionRequest), CREATED);
    }

    /**
     * Encerra a sessão de votação associada à pauta e sessão informadas.
     *
     * <p><strong>HTTP</strong>: {@code PATCH /v1/voting/{agendaId}/session/{sessionId}}</p>
     *
     * @param agendaId identificador da pauta.
     * @param sessionId identificador da sessão a ser encerrada.
     * @return {@link ResponseEntity} contendo {@link FinishResponseDTO} com o resumo do encerramento e status {@code 200 OK}.
     */
    @PatchMapping("/{agendaId}/session/{sessionId}")
    public ResponseEntity<FinishResponseDTO> finishSession(
            @PathVariable Long agendaId,
            @PathVariable Long sessionId
    ) {
        return ResponseEntity.ok(sessionUseCase.finish(agendaId, sessionId));
    }

    /**
     * Registra um voto na sessão de votação indicada.
     *
     * <p><strong>HTTP</strong>: {@code POST /v1/voting/{agendaId}/session/{sessionId}/vote}</p>
     *
     * @param voteRequest payload do voto; validado por {@link jakarta.validation.Valid}.
     * @param agendaId identificador da pauta relacionada ao voto.
     * @param sessionId identificador da sessão onde o voto será computado.
     * @return {@link ResponseEntity} contendo {@link VoteResponseDTO} e status {@code 201 Created}.
     */
    @PostMapping("/{agendaId}/session/{sessionId}/vote")
    public ResponseEntity<VoteResponseDTO> createVote(
            @Valid @RequestBody VoteRequestDTO voteRequest,
            @PathVariable Long agendaId,
            @PathVariable Long sessionId
    ) {
        return new ResponseEntity<>(voteUseCase.create(agendaId, sessionId, voteRequest), CREATED);
    }
}
