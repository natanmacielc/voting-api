package br.com.natan.voting.presentation.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ErrorResponseDTO {
    private String message;
    private LocalDateTime timestamp;
    private Integer status;
    private String error;
    private String path;
}
