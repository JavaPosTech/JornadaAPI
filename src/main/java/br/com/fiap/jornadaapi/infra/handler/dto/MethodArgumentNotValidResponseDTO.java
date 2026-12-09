package br.com.fiap.jornadaapi.infra.handler.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MethodArgumentNotValidResponseDTO(

        @Schema(example = "linhaDeCuidado")
        String campo,

        @Schema(example = "A linha de cuidado é obrigatória!")
        String mensagem

) {}