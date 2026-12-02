package com.systemdoc.systemdocpoc.assinatura.application.port.out;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;

import java.util.UUID;

public interface AssinaturaRepositoryPort {

    void registrar(Assinatura assinatura);

    boolean verificarExistencia(UUID documentoId);

    void remover(UUID documentoId);
}
