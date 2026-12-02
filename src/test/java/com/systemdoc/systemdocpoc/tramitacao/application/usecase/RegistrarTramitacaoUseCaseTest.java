package com.systemdoc.systemdocpoc.tramitacao.application.usecase;

import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRegistradaEvent;
import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoInvalidaException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class RegistrarTramitacaoUseCaseTest {

    @Mock
    private TramitacaoRepositoryPort tramitacaoRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private RegistrarTramitacaoUseCase useCase;

    @Test
    void deveRegistrarTramitacaoQuandoNaoExistirPendencia() {
        Tramitacao tramitacao = novaTramitacao();

        when(tramitacaoRepository.verificarTramitacaoPendenteDeAceite(tramitacao.getDocumentoId())).thenReturn(false);
        when(tramitacaoRepository.registrar(tramitacao)).thenReturn(tramitacao);

        Tramitacao resultado = useCase.registrar(tramitacao);

        verify(tramitacaoRepository).registrar(tramitacao);
        verify(eventPublisher).publishEvent(new TramitacaoRegistradaEvent(
                tramitacao.getDocumentoId(),
                tramitacao.getUnidadeOrigemId(),
                tramitacao.getUnidadeDestinoId()));
        assertEquals(tramitacao, resultado);
    }

    @Test
    void naoDeveRegistrarQuandoJaExistirTramitacaoPendente() {
        Tramitacao tramitacao = novaTramitacao();

        when(tramitacaoRepository.verificarTramitacaoPendenteDeAceite(tramitacao.getDocumentoId())).thenReturn(true);

        assertThrows(TramitacaoInvalidaException.class, () -> useCase.registrar(tramitacao));

        verify(tramitacaoRepository, never()).registrar(tramitacao);
        verify(eventPublisher, never()).publishEvent(any());
    }

    private static Tramitacao novaTramitacao() {
        return new Tramitacao(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Servidor",
                "Despacho"
        );
    }
}
