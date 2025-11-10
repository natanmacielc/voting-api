package br.com.natan.voting.presentation.dto;

import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SessionRequestDTO {
    @Positive
    private Long durationInS;
}
