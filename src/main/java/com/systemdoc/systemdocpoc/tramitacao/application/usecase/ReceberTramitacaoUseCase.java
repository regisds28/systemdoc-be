package com.systemdoc.systemdocpoc.tramitacao.application.usecase;

import com.systemdoc.systemdocpoc.tramitacao.application.port.in.ReceberTramitacaoPort;
import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoNaoEncontradaException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class ReceberTramitacaoUseCase implements ReceberTramitacaoPort {

    private final TramitacaoRepositoryPort tramitacaoRepository;

    @Override
    public Tramitacao receber(UUID tramitacaoId) {
        Tramitacao tramitacao = tramitacaoRepository.buscarPorId(tramitacaoId)
                .orElseThrow(() -> new TramitacaoNaoEncontradaException(tramitacaoId));

        tramitacao.receber();
        return tramitacaoRepository.registrar(tramitacao);
    }
}
