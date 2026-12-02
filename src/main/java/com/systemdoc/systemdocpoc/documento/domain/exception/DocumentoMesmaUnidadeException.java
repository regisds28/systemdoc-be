package com.systemdoc.systemdocpoc.documento.domain.exception;

public class DocumentoMesmaUnidadeException extends DocumentoInvalidoException {

    public DocumentoMesmaUnidadeException() {
        super("Unidade de destino deve ser diferente da unidade de origem");
    }
}
