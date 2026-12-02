package com.systemdoc.systemdocpoc.assinatura.application.port.out;

import java.util.UUID;

public interface MarcarDocumentoAssinadoPort {

    void marcarAssinado(UUID documentoId);
}
