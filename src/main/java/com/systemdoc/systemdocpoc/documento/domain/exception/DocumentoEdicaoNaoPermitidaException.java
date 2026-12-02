package com.systemdoc.systemdocpoc.documento.domain.exception;

public class DocumentoEdicaoNaoPermitidaException extends DocumentoInvalidoException {

    public DocumentoEdicaoNaoPermitidaException() {
        super("Documento assinado ou arquivado não pode ser editado");
    }
}
