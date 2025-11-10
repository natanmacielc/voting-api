package br.com.natan.voting.presentation.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class SessionResponseDTO {
    private Long id;

    private Long duration;

    private LocalDateTime createdAt;

    private AgendaResponseDTO agenda;
}
