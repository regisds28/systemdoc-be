package com.systemdoc.systemdocpoc.documento.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EditarDocumentoRequest(
        @NotBlank(message = "título é obrigatório")
        @Size(max = 255, message = "título deve ter no máximo 255 caracteres")
        String titulo,
        @NotBlank(message = "tipo é obrigatório")
        @Size(max = 255, message = "tipo deve ter no máximo 255 caracteres")
        String tipo,
        @NotBlank(message = "conteúdo é obrigatório")
        @Size(max = 4000, message = "conteúdo deve ter no máximo 4000 caracteres")
        String conteudo) {
}
