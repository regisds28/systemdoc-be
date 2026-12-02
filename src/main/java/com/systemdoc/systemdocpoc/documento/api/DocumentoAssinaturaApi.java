package com.systemdoc.systemdocpoc.documento.api;

import java.util.UUID;

public interface DocumentoAssinaturaApi {

    void marcarAssinado(UUID documentoId) throws DocumentoAssinaturaNaoEncontradoException;
}
