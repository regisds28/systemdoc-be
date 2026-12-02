package com.systemdoc.systemdocpoc.documento.application.port.in;

import com.systemdoc.systemdocpoc.documento.adapter.in.web.dto.ProtocoloDocumentoRequest;
import com.systemdoc.systemdocpoc.documento.domain.Documento;

public interface ProtocolarDocumentoPort {

    Documento protocolar(ProtocoloDocumentoRequest request);
}
