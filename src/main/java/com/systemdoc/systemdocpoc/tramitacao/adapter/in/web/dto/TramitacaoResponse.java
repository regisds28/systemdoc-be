package com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TramitacaoResponse(
        UUID id,
        UUID documentoId,
        UUID unidadeOrigemId,
        UUID unidadeDestinoId,
        String despachante,
        String despacho,
        String statusRecebimento,
        OffsetDateTime tramitadoEm,
        OffsetDateTime recebidoEm,
        OffsetDateTime recusadoEm,
        String justificativaRecusa) {
}
