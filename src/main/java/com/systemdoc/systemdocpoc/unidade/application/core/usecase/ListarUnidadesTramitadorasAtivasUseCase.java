package com.systemdoc.systemdocpoc.unidade.application.core.usecase;

import com.systemdoc.systemdocpoc.unidade.application.port.in.ListarUnidadesTramitadorasAtivasPort;
import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class ListarUnidadesTramitadorasAtivasUseCase implements ListarUnidadesTramitadorasAtivasPort {

    private final UnidadeTramitadoraRepositoryPort unidadeRepository;

    @Override
    public Page<UnidadeTramitadora> listarAtivas(Pageable pageable) {
        return unidadeRepository.findAllAtivas(pageable);
    }
}
