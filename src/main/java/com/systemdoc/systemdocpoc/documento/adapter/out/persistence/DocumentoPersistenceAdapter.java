package com.systemdoc.systemdocpoc.documento.adapter.out.persistence;

import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoProtocoloDuplicadoException;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class DocumentoPersistenceAdapter implements DocumentoRepositoryPort {

    private static final String UK_DOCUMENTOS_PROTOCOLO = "uk_documentos_protocolo";

    private final DocumentoJpaRepository documentoJpaRepository;
    private final DocumentoPersistenceMapper documentoPersistenceMapper;

    @Override
    public Documento registrar(Documento documento) {
        var entity = documentoPersistenceMapper.toEntity(documento);
        try {
            return documentoPersistenceMapper.toDomain(documentoJpaRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            if (violouConstraintDeProtocoloDuplicado(exception)) {
                throw new DocumentoProtocoloDuplicadoException(documento.getProtocolo());
            }
            throw exception;
        }
    }

    @Override
    public Optional<Documento> buscarPorId(UUID documentoId) {
        return documentoJpaRepository.findById(documentoId)
                .map(documentoPersistenceMapper::toDomain);
    }

    private boolean violouConstraintDeProtocoloDuplicado(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof ConstraintViolationException constraintException
                    && UK_DOCUMENTOS_PROTOCOLO.equals(constraintException.getConstraintName())) {
                return true;
            }

            if (current.getMessage() != null && current.getMessage().contains(UK_DOCUMENTOS_PROTOCOLO)) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}
