package com.systemdoc.systemdocpoc.unidade.application.port.out;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface UnidadeTramitadoraRepositoryPort {

    UnidadeTramitadora save(UnidadeTramitadora unidade);

    Optional<UnidadeTramitadora> findById(UUID unidadeId);

    Page<UnidadeTramitadora> findAllAtivas(Pageable pageable);
}
