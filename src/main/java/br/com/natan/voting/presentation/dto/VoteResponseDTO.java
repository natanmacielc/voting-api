package br.com.natan.voting.presentation.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VoteResponseDTO {
    private Long id;

    private String associateId;

    private Boolean vote;

    private LocalDateTime createdAt;
}
