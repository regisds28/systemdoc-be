package com.systemdoc.systemdocpoc.leitura.api;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentoEnviado(
        UUID documentoId,
        String protocolo,
        String titulo,
        String tipo,
        String unidade_tramitadora,
        OffsetDateTime tramitado_em,
        String status) {
}
