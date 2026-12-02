package com.systemdoc.systemdocpoc.unidade.application.core.domain.exception;

public class UnidadeSiglaDuplicadaException extends RuntimeException {

    public UnidadeSiglaDuplicadaException(String sigla) {
        super("Já existe unidade com sigla: " + sigla);
    }
}
