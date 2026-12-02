package com.systemdoc.systemdocpoc.documento.domain.exception;

public class DocumentoUnidadeDestinoInvalidaException extends DocumentoInvalidoException {

    public DocumentoUnidadeDestinoInvalidaException() {
        super("Documento não está na unidade de destino informada");
    }
}
