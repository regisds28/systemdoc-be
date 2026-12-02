package com.systemdoc.systemdocpoc.unidade.adapter.out.repository;

import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.exception.UnidadeSiglaDuplicadaException;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class UnidadeTramitadoraRepositoryJpaAdapter implements UnidadeTramitadoraRepositoryPort {

    private static final String UK_UNIDADES_TRAMITADORAS_SIGLA = "uk_unidades_tramitadoras_sigla";
    private final UnidadeTramitadoraJpaRepository repository;
    private final UnidadeTramitadoraPersistenceMapper mapper;

    @Override
    public UnidadeTramitadora save(UnidadeTramitadora unidade) {
        try {
            return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(unidade)));
        } catch (DataIntegrityViolationException exception) {
            if (violouConstraintDeSiglaDuplicada(exception)) {
                throw new UnidadeSiglaDuplicadaException(unidade.getSigla());
            }
            throw exception;
        }
    }

    @Override
    public Optional<UnidadeTramitadora> findById(UUID unidadeId) {
        return repository.findById(unidadeId)
                .map(mapper::toDomain);
    }

    @Override
    public Page<UnidadeTramitadora> findAllAtivas(Pageable pageable) {
        return repository.findByAtivaTrue(pageable)
                .map(mapper::toDomain);
    }

    private boolean violouConstraintDeSiglaDuplicada(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof ConstraintViolationException constraintException
                    && UK_UNIDADES_TRAMITADORAS_SIGLA.equals(constraintException.getConstraintName())) {
                return true;
            }

            if (current.getMessage() != null && current.getMessage().contains(UK_UNIDADES_TRAMITADORAS_SIGLA)) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}
