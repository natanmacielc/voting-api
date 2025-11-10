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
public class VoteResponseDTO {
    private Long id;

    private String associateId;

    private Boolean vote;

    private LocalDateTime createdAt;
}
