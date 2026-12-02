package com.systemdoc.systemdocpoc.assinatura.application.core.usecase;

import com.systemdoc.systemdocpoc.assinatura.application.port.out.AssinaturaRepositoryPort;
import com.systemdoc.systemdocpoc.assinatura.application.port.out.MarcarDocumentoAssinadoPort;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaInvalidoException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class AssinarDocumentoUseCaseTest {

    @Mock
    private AssinaturaRepositoryPort assinaturaRepository;

    @Mock
    private MarcarDocumentoAssinadoPort marcarDocumentoAssinadoPort;

    @InjectMocks
    private AssinarDocumentoUseCase useCase;

    @Test
    void deveAssinarCadaDocumentoUmaUnicaVezRespeitandoOrdemDeEntrada() {
        UUID documentoA = UUID.randomUUID();
        UUID documentoB = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoA)).thenReturn(false);
        when(assinaturaRepository.verificarExistencia(documentoB)).thenReturn(false);

        useCase.assinar(List.of(documentoA, documentoB, documentoA));

        ArgumentCaptor<Assinatura> captor = ArgumentCaptor.forClass(Assinatura.class);
        verify(assinaturaRepository, times(2)).registrar(captor.capture());
        verify(marcarDocumentoAssinadoPort).marcarAssinado(documentoA);
        verify(marcarDocumentoAssinadoPort).marcarAssinado(documentoB);

        assertEquals(List.of(documentoA, documentoB),
                captor.getAllValues().stream().map(Assinatura::getDocumentoId).toList());
    }

    @Test
    void deveIgnorarDocumentoJaAssinadoSemCriarNovaAssinatura() {
        UUID documentoId = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoId)).thenReturn(true);

        useCase.assinar(List.of(documentoId));

        verify(marcarDocumentoAssinadoPort, never()).marcarAssinado(documentoId);
        verify(assinaturaRepository, never()).registrar(any(Assinatura.class));
        verify(assinaturaRepository).verificarExistencia(eq(documentoId));
    }

    @Test
    void deveTratarComoNoOpQuandoDocumentoJaTiverSidoAssinadoConcorrentemente() {
        UUID documentoId = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoId)).thenReturn(false, true);
        doThrow(new DocumentoParaAssinaturaInvalidoException("Documento com status ASSINADO não pode ser assinado"))
                .when(marcarDocumentoAssinadoPort)
                .marcarAssinado(documentoId);

        useCase.assinar(List.of(documentoId));

        verify(marcarDocumentoAssinadoPort).marcarAssinado(documentoId);
        verify(assinaturaRepository, times(2)).verificarExistencia(documentoId);
        verify(assinaturaRepository, never()).registrar(any(Assinatura.class));
    }

    @Test
    void devePropagarDocumentoInvalidoQuandoNaoHouverAssinaturaPersistida() {
        UUID documentoId = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoId)).thenReturn(false, false);
        doThrow(new DocumentoParaAssinaturaInvalidoException("Documento com status ARQUIVADO não pode ser assinado"))
                .when(marcarDocumentoAssinadoPort)
                .marcarAssinado(documentoId);

        DocumentoParaAssinaturaInvalidoException exception = assertThrows(
                DocumentoParaAssinaturaInvalidoException.class,
                () -> useCase.assinar(List.of(documentoId))
        );

        assertEquals("Documento com status ARQUIVADO não pode ser assinado", exception.getMessage());
        verify(marcarDocumentoAssinadoPort).marcarAssinado(documentoId);
        verify(assinaturaRepository, times(2)).verificarExistencia(documentoId);
        verify(assinaturaRepository, never()).registrar(any(Assinatura.class));
    }
}
