package com.systemdoc.systemdocpoc.documento.adapter.in.web.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentoResponse(
        UUID documentoId,
        String protocolo,
        String titulo,
        String tipo,
        String conteudo,
        String status,
        String situacaoTramitacaoAtual,
        UUID unidadeAtualId,
        OffsetDateTime criadoEm) {
}
