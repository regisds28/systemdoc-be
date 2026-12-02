package com.systemdoc.systemdocpoc.unidade.adapter.in.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastrarUnidadeRequest(
        @NotBlank(message = "sigla é obrigatória")
        @Size(max = 255, message = "sigla deve ter no máximo 255 caracteres")
        String sigla,
        @NotBlank(message = "nome é obrigatório")
        @Size(max = 255, message = "nome deve ter no máximo 255 caracteres")
        String nome) {
}
