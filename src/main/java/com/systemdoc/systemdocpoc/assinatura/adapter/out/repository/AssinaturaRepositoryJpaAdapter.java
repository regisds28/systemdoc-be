package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import com.systemdoc.systemdocpoc.assinatura.application.port.out.AssinaturaRepositoryPort;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
class AssinaturaRepositoryJpaAdapter implements AssinaturaRepositoryPort {

    private final AssinaturaJpaRepository assinaturaJpaRepository;

    @Override
    @Transactional
    public void registrar(Assinatura assinatura) {
        assinaturaJpaRepository.registrarSeAusente(
                assinatura.getId(),
                assinatura.getDocumentoId(),
                assinatura.getAssinadoEm()
        );
    }

    @Override
    public boolean verificarExistencia(UUID documentoId) {
        return assinaturaJpaRepository.existsByDocumentoId(documentoId);
    }

    @Override
    @Transactional
    public void remover(UUID documentoId) {
        assinaturaJpaRepository.deleteByDocumentoId(documentoId);
    }
}
