package com.systemdoc.systemdocpoc.tramitacao.domain.exception;

import java.util.UUID;

public class TramitacaoNaoEncontradaException extends RuntimeException {

    public TramitacaoNaoEncontradaException(UUID tramitacaoId) {
        super("Não foi encontrada uma tramitação com id: " + tramitacaoId);
    }
}
