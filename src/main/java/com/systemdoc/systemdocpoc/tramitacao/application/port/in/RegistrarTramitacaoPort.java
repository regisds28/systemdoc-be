package com.systemdoc.systemdocpoc.tramitacao.application.port.in;

import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;

public interface RegistrarTramitacaoPort {

    Tramitacao registrar(Tramitacao tramitacao);
}
