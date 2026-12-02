package com.systemdoc.systemdocpoc.documento.domain.exception;

public class DocumentoUnidadeAtualObrigatoriaException extends DocumentoInvalidoException {

    public DocumentoUnidadeAtualObrigatoriaException() {
        super("unidadeAtualId é obrigatório");
    }
}
