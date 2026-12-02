package com.systemdoc.systemdocpoc.documento.api;

import java.util.UUID;

public interface DocumentoCancelarAssinaturaApi {

    void marcarCancelarAssinatura(UUID documentoId) throws DocumentoCancelarAssinaturaNaoEncontradoException;
}
