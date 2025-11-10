package br.com.natan.voting.application.usecase;

import br.com.natan.voting.domain.model.Agenda;
import br.com.natan.voting.infrastructure.repository.AgendaRepository;
import br.com.natan.voting.presentation.dto.AgendaRequestDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgendaUseCaseTest {
    @InjectMocks
    private AgendaUseCase agendaUseCase;
    @Mock
    private AgendaRepository agendaRepository;


    @Test
    void givenAgendaRequest__thenCreateAgenda() {
        final AgendaRequestDTO agendaRequestDTO = new AgendaRequestDTO();
        agendaRequestDTO.setName("Test");
        agendaRequestDTO.setDescription("Test");
        final Agenda agenda = Agenda.builder()
                .id(1L)
                .name("Test")
                .description("Test")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();
        when(agendaRepository.saveAndFlush(any())).thenReturn(agenda);
        assertNotNull(agendaUseCase.create(agendaRequestDTO));
    }
}