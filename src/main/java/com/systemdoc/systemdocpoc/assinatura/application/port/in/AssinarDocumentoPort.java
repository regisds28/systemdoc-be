package com.systemdoc.systemdocpoc.assinatura.application.port.in;

import java.util.List;
import java.util.UUID;

public interface AssinarDocumentoPort {

    void assinar(List<UUID> documentoIds);
}
