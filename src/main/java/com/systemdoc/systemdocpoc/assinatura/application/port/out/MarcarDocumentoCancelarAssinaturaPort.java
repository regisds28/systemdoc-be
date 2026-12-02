package com.systemdoc.systemdocpoc.assinatura.application.port.out;

import java.util.UUID;

public interface MarcarDocumentoCancelarAssinaturaPort {

    void marcarCancelarAssinatura(UUID documentoId);
}
