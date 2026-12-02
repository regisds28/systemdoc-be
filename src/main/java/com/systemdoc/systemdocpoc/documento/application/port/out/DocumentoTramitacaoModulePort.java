package com.systemdoc.systemdocpoc.documento.application.port.out;

import java.util.UUID;

public interface DocumentoTramitacaoModulePort {

    boolean verificarTramitacaoPendenteDeAceite(UUID documentoId);
}
