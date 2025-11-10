package br.com.natan.voting.application.usecase;

import br.com.natan.voting.application.mapper.impl.AgendaRequestMapper;
import br.com.natan.voting.application.mapper.impl.AgendaResponseMapper;
import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.infrastructure.repository.AgendaRepository;
import br.com.natan.voting.presentation.dto.AgendaRequestDTO;
import br.com.natan.voting.presentation.dto.AgendaResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Caso de uso responsável pela criação de pautas (agendas) de votação.
 * <p>
 * Realiza o mapeamento do {@link AgendaRequestDTO} para a entidade {@link Agenda},
 * persiste no repositório e retorna o {@link AgendaResponseDTO} correspondente.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class AgendaUseCase {
    private final AgendaRepository agendaRepository;
    private final AgendaRequestMapper agendaRequestMapper = new AgendaRequestMapper();
    private final AgendaResponseMapper agendaResponseMapper = new AgendaResponseMapper();

    /**
     * Cria uma nova pauta a partir dos dados informados.
     *
     * @param agendaRequest payload de criação da pauta.
     * @return {@link AgendaResponseDTO} representando a pauta persistida.
     */
    public AgendaResponseDTO create(AgendaRequestDTO agendaRequest) {
        final Agenda agenda = agendaRequestMapper.map(agendaRequest);
        return agendaResponseMapper.map(agendaRepository.saveAndFlush(agenda));
    }
}
