package com.systemdoc.systemdocpoc.leitura.api;

import java.util.UUID;

public record DocumentoAreaTrabalho(
        UUID documentoId,
        String protocolo,
        String titulo,
        String tipo,
        String status) {
}
