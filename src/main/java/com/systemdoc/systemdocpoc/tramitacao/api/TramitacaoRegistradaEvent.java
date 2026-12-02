package com.systemdoc.systemdocpoc.tramitacao.api;

import java.util.UUID;

public record TramitacaoRegistradaEvent(
        UUID documentoId,
        UUID unidadeOrigemId,
        UUID unidadeDestinoId) {

}
