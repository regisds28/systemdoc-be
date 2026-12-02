package com.systemdoc.systemdocpoc.tramitacao.application.usecase;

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

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ReceberTramitacaoUseCaseTest {

    @Mock
    private TramitacaoRepositoryPort tramitacaoRepository;

    @InjectMocks
    private ReceberTramitacaoUseCase useCase;

    @Test
    void deveReceberTramitacaoPorId() {
        UUID tramitacaoId = UUID.randomUUID();
        Tramitacao tramitacao = new Tramitacao(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "despachante",
                "despacho"
        );
        tramitacao.setId(tramitacaoId);

        when(tramitacaoRepository.buscarPorId(tramitacaoId)).thenReturn(Optional.of(tramitacao));
        when(tramitacaoRepository.registrar(any(Tramitacao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tramitacao recebida = useCase.receber(tramitacaoId);

        ArgumentCaptor<Tramitacao> captor = ArgumentCaptor.forClass(Tramitacao.class);
        verify(tramitacaoRepository).registrar(captor.capture());
        assertEquals(StatusTramitacao.RECEBIDA, captor.getValue().getStatusRecebimento());
        assertEquals(StatusTramitacao.RECEBIDA, recebida.getStatusRecebimento());
    }

    @Test
    void deveLancarErroQuandoTramitacaoNaoExiste() {
        UUID tramitacaoId = UUID.randomUUID();
        when(tramitacaoRepository.buscarPorId(tramitacaoId)).thenReturn(Optional.empty());

        assertThrows(TramitacaoNaoEncontradaException.class, () -> useCase.receber(tramitacaoId));
    }
}
