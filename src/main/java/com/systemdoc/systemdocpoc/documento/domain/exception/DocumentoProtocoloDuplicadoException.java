package com.systemdoc.systemdocpoc.documento.domain.exception;

public class DocumentoProtocoloDuplicadoException extends DocumentoInvalidoException {

    public DocumentoProtocoloDuplicadoException(String protocolo) {
        super("Já existe documento com protocolo: " + protocolo);
    }
}
