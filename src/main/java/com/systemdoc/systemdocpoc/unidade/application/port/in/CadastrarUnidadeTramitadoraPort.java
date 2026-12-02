package com.systemdoc.systemdocpoc.unidade.application.port.in;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;

public interface CadastrarUnidadeTramitadoraPort {

    UnidadeTramitadora cadastrar(String sigla, String nome);
}
