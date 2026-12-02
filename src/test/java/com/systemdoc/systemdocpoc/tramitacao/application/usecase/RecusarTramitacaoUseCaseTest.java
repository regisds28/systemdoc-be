package com.systemdoc.systemdocpoc.tramitacao.application.usecase;

import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRecusadaEvent;
import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import com.systemdoc.systemdocpoc.tramitacao.domain.StatusTramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoNaoEncontradaException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class RecusarTramitacaoUseCaseTest {

    @Mock
    private TramitacaoRepositoryPort tramitacaoRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private RecusarTramitacaoUseCase useCase;

    @Test
    void deveRecusarTramitacaoPorIdEPublicarEvento() {
        UUID tramitacaoId = UUID.randomUUID();
        UUID documentoId = UUID.randomUUID();
        UUID origemId = UUID.randomUUID();
        UUID destinoId = UUID.randomUUID();

        Tramitacao tramitacao = new Tramitacao(
                documentoId,
                origemId,
                destinoId,
                "despachante",
                "despacho"
        );
        tramitacao.setId(tramitacaoId);

        when(tramitacaoRepository.buscarPorId(tramitacaoId)).thenReturn(Optional.of(tramitacao));
        when(tramitacaoRepository.registrar(any(Tramitacao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tramitacao recusada = useCase.recusar(tramitacaoId, "justificativa valida");

        ArgumentCaptor<Tramitacao> captor = ArgumentCaptor.forClass(Tramitacao.class);
        verify(tramitacaoRepository).registrar(captor.capture());
        verify(eventPublisher).publishEvent(new TramitacaoRecusadaEvent(documentoId, origemId, destinoId));

        assertEquals(StatusTramitacao.RECUSADA, captor.getValue().getStatusRecebimento());
        assertEquals(StatusTramitacao.RECUSADA, recusada.getStatusRecebimento());
    }

    @Test
    void deveLancarErroQuandoTramitacaoNaoExiste() {
        UUID tramitacaoId = UUID.randomUUID();
        when(tramitacaoRepository.buscarPorId(tramitacaoId)).thenReturn(Optional.empty());

        assertThrows(TramitacaoNaoEncontradaException.class,
                () -> useCase.recusar(tramitacaoId, "justificativa valida"));

        verify(eventPublisher, never()).publishEvent(any());
    }
}
