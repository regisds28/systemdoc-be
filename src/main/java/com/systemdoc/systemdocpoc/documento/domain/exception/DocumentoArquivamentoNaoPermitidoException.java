package com.systemdoc.systemdocpoc.documento.domain.exception;

public class DocumentoArquivamentoNaoPermitidoException extends DocumentoInvalidoException {

    public DocumentoArquivamentoNaoPermitidoException() {
        super("Documento com tramitação pendente não pode ser arquivado");
    }
}
