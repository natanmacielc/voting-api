package br.com.natan.voting.presentation.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AgendaResponseDTO {
    private Long id;

    private String name;

    private String description;

    private LocalDateTime createdAt;
}
