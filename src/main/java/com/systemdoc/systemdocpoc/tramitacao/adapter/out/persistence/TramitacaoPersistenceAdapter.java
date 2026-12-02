package com.systemdoc.systemdocpoc.tramitacao.adapter.out.persistence;

import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import com.systemdoc.systemdocpoc.tramitacao.domain.StatusTramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoInvalidaException;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class TramitacaoPersistenceAdapter implements TramitacaoRepositoryPort {

    private static final String UK_TRAMITACOES_DOCUMENTO_PENDENTE = "uk_tramitacoes_documento_pendente";
    private static final String MSG_DOCUMENTO_COM_TRAMITACAO_PENDENTE = "Documento já possui tramitação pendente.";

    private final TramitacaoJpaRepository tramitacaoJpaRepository;
    private final TramitacaoPersistenceMapper tramitacaoPersistenceMapper;

    @Override
    public Tramitacao registrar(Tramitacao tramitacao) {
        var entity = tramitacaoPersistenceMapper.toEntity(tramitacao);
        try {
            return tramitacaoPersistenceMapper.toDomain(tramitacaoJpaRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            if (violouConstraintDeTramitacaoPendente(exception)) {
                throw new TramitacaoInvalidaException(MSG_DOCUMENTO_COM_TRAMITACAO_PENDENTE);
            }
            throw exception;
        }
    }

    @Override
    public Optional<Tramitacao> buscarPorId(UUID tramitacaoId) {
        return tramitacaoJpaRepository.findById(tramitacaoId)
                .map(tramitacaoPersistenceMapper::toDomain);
    }

    @Override
    public List<Tramitacao> buscarTramitacoesPorUnidadeId(UUID unidadeId) {
        return tramitacaoJpaRepository.findByUnidadeOrigemId(unidadeId).stream()
                .map(tramitacaoPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean verificarTramitacaoPendenteDeAceite(UUID documentoId) {
        return tramitacaoJpaRepository.existsByDocumentoIdAndStatusRecebimento(documentoId, StatusTramitacao.PENDENTE_RECEBIMENTO);
    }

    private boolean violouConstraintDeTramitacaoPendente(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {

            if (current instanceof ConstraintViolationException constraintException
                    && UK_TRAMITACOES_DOCUMENTO_PENDENTE.equals(constraintException.getConstraintName())) {
                return true;
            }

            if (current.getMessage() != null && current.getMessage().contains(UK_TRAMITACOES_DOCUMENTO_PENDENTE)) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}
