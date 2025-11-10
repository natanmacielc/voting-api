package br.com.natan.voting.presentation.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FinishResponseDTO {
    private String agenda;
    private String description;
    private LocalDateTime finishedAt;
    private Long totalVotes;
    private Long favorableVotes;
    private Long unfavorableVotes;
}
