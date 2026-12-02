package com.systemdoc.systemdocpoc.unidade.application.port.in;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;

import java.util.UUID;

public interface BuscarUnidadeTramitadoraPort {

    UnidadeTramitadora buscar(UUID unidadeId);
}
