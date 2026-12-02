package com.systemdoc.systemdocpoc.tramitacao.application.port.in;

import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;

import java.util.UUID;

public interface ReceberTramitacaoPort {

    Tramitacao receber(UUID tramitacaoId);
}
