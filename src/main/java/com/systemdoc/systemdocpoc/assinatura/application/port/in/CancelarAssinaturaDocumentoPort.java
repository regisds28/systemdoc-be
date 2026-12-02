package com.systemdoc.systemdocpoc.assinatura.application.port.in;

import java.util.List;
import java.util.UUID;

public interface CancelarAssinaturaDocumentoPort {

    void cancelarAssinatura(List<UUID> documentoIds);
}
