package com.systemdoc.systemdocpoc.leitura.api;

import java.util.UUID;

public record DocumentoArquivado(
        UUID documentoId,
        String protocolo,
        String titulo,
        String tipo,
        String status) {
}
