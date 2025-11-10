package br.com.natan.voting.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AgendaRequestDTO {
    @NotBlank
    private String name;

    private String description;
}
