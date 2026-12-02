package com.systemdoc.systemdocpoc.documento.application.port.out;

import com.systemdoc.systemdocpoc.documento.domain.Documento;

import java.util.Optional;
import java.util.UUID;

public interface DocumentoRepositoryPort {

    Documento registrar(Documento documento);

    Optional<Documento> buscarPorId(UUID documentoId);
}
