package com.systemdoc.systemdocpoc.tramitacao.api;

import java.util.UUID;

public record TramitacaoRecusadaEvent(
        UUID documentoId,
        UUID unidadeOrigemId,
        UUID unidadeDestinoId) {

}
