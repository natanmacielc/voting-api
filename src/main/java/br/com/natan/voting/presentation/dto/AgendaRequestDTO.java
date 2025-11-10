package br.com.natan.voting.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AgendaRequestDTO {
    @NotBlank
    @NotNull
    private String name;

    private String description;
}
