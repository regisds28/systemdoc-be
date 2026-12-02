package com.systemdoc.systemdocpoc.documento.application.port.in;

import com.systemdoc.systemdocpoc.documento.domain.Documento;

import java.util.UUID;

public interface BuscarDocumentoPort {

    Documento buscar(UUID documentoId);
}
