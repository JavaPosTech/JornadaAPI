package br.com.fiap.jornadaapi.infra.handler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.net.URI;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(

        @Schema(example = "400")
        int status,

        @Schema(example = "Erro de Validação!")
        String title,

        @Schema(example = "/v1/jornadas")
        String instance,

        @Schema(example = "/JornadaAPI/problems/erro-de-validacao")
        URI type,

        @Schema(example = "A requisição contém dados inválidos!")
        String detail,

        Object errors,

        @Schema(example = "07/12/2026 - 17:30:00")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy - HH:mm:ss")
        LocalDateTime timestamp

) {
    public ErrorResponseDTO(int status, String title, String instance, String type, String detail, Object errors) {
        this(status, title, instance, URI.create(type), detail, errors, LocalDateTime.now());
    }

    public ErrorResponseDTO(int status, String title, String instance, String type, String detail) {
        this(status, title, instance, URI.create(type), detail, null, LocalDateTime.now());
    }
}