package com.systemdoc.systemdocpoc.tramitacao.api;

import java.util.UUID;

public interface TramitacaoDocumentoApi {

    boolean verificarTramitacaoPendenteDeAceite(UUID documentoId);
}
