package com.systemdoc.systemdocpoc.documento.domain.exception;

public class DocumentoUnidadeOrigemInvalidaException extends DocumentoInvalidoException {

    public DocumentoUnidadeOrigemInvalidaException() {
        super("Documento não pertence à unidade de origem informada");
    }
}
