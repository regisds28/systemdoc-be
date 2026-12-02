package com.systemdoc.systemdocpoc.assinatura.adapter.in.controller.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record AssinarDocumentosRequest(
        @NotEmpty(message = "A lista de documentos não pode estar vazia")
        List<@NotNull UUID> documentoIds) {
}
