package com.systemdoc.systemdocpoc.unidade.application.core.domain.exception;

import java.util.UUID;

public class UnidadeNaoEncontradaException extends RuntimeException {

    public UnidadeNaoEncontradaException(UUID unidadeId) {
        super("Unidade não encontrada: " + unidadeId);
    }
}
