package com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegistrarTramitacaoRequest(
        @NotNull(message = "documentoId é obrigatório")
        UUID documentoId,
        @NotNull(message = "unidadeOrigemId é obrigatório")
        UUID unidadeOrigemId,
        @NotNull(message = "unidadeDestinoId é obrigatório")
        UUID unidadeDestinoId,
        @NotBlank(message = "despachante é obrigatório")
        @Size(max = 255, message = "despachante deve ter no máximo 255 caracteres")
        String despachante,
        @NotBlank(message = "despacho é obrigatório")
        @Size(max = 2000, message = "despacho deve ter no máximo 2000 caracteres")
        String despacho) {
}
