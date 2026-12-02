package com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecusarTramitacaoRequest(
        @NotBlank(message = "justificativaRecusa é obrigatória")
        @Size(max = 2000, message = "justificativaRecusa deve ter no máximo 2000 caracteres")
        String justificativaRecusa) {
}
