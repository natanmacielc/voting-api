package br.com.natan.voting.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponseDTO {
    private Long id;

    private Long duration;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private AgendaResponseDTO agenda;
}
