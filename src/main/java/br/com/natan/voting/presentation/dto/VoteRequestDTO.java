package br.com.natan.voting.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VoteRequestDTO {
    @NotBlank
    @NotNull
    private String associateId;

    @NotNull
    private Boolean vote;
}
