package br.com.natan.voting.presentation.resource;

import br.com.natan.voting.application.usecase.AgendaUseCase;
import br.com.natan.voting.application.usecase.SessionUseCase;
import br.com.natan.voting.application.usecase.VoteUseCase;
import br.com.natan.voting.presentation.dto.AgendaRequestDTO;
import br.com.natan.voting.presentation.dto.AgendaResponseDTO;
import br.com.natan.voting.presentation.dto.SessionRequestDTO;
import br.com.natan.voting.presentation.dto.SessionResponseDTO;
import br.com.natan.voting.presentation.dto.VoteRequestDTO;
import br.com.natan.voting.presentation.dto.VoteResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/v1/voting")
@RequiredArgsConstructor
public class VotingResource {
    private final AgendaUseCase agendaUseCase;
    private final SessionUseCase sessionUseCase;
    private final VoteUseCase voteUseCase;

    @PostMapping
    public ResponseEntity<AgendaResponseDTO> createAgenda(@Valid @RequestBody AgendaRequestDTO agendaRequest) {
        return new ResponseEntity<>(agendaUseCase.create(agendaRequest), CREATED);
    }

    @PostMapping("/{agendaId}/session")
    public ResponseEntity<SessionResponseDTO> createSession(
            @Valid @RequestBody SessionRequestDTO sessionRequest,
            @PathVariable Long agendaId
    ) {
        return new ResponseEntity<>(sessionUseCase.create(agendaId, sessionRequest), CREATED);
    }

    @PostMapping("/{votingId}/session/{sessionId}/vote")
    public ResponseEntity<VoteResponseDTO> createVote(
            @Valid @RequestBody VoteRequestDTO voteRequest,
            @PathVariable Long votingId,
            @PathVariable Long sessionId
    ) {
        return new ResponseEntity<>(voteUseCase.create(sessionId, voteRequest), CREATED);
    }
}
