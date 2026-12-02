package com.systemdoc.systemdocpoc.unidade.application.core.usecase;

import com.systemdoc.systemdocpoc.unidade.application.port.in.BuscarUnidadeTramitadoraPort;
import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.exception.UnidadeNaoEncontradaException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class BuscarUnidadeTramitadoraUseCase implements BuscarUnidadeTramitadoraPort {

    private final UnidadeTramitadoraRepositoryPort unidadeRepository;

    @Override
    public UnidadeTramitadora buscar(UUID unidadeId) {
        return unidadeRepository.findById(unidadeId)
                .orElseThrow(() -> new UnidadeNaoEncontradaException(unidadeId));
    }
}
