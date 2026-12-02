package com.systemdoc.systemdocpoc.assinatura.application.core.usecase;

import com.systemdoc.systemdocpoc.assinatura.application.port.out.AssinaturaRepositoryPort;
import com.systemdoc.systemdocpoc.assinatura.application.port.out.MarcarDocumentoCancelarAssinaturaPort;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaInvalidoException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class CancelarAssinaturaUseCaseTest {

    @Mock
    private AssinaturaRepositoryPort assinaturaRepository;

    @Mock
    private MarcarDocumentoCancelarAssinaturaPort marcarDocumentoCancelarAssinaturaPort;

    @InjectMocks
    private CancelarAssinaturaUseCase useCase;

    @Test
    void deveCancelarAssinaturaDeCadaDocumentoUmaUnicaVezRespeitandoOrdemDeEntrada() {
        UUID documentoA = UUID.randomUUID();
        UUID documentoB = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoA)).thenReturn(true);
        when(assinaturaRepository.verificarExistencia(documentoB)).thenReturn(true);

        useCase.cancelarAssinatura(List.of(documentoA, documentoB, documentoA));

        verify(marcarDocumentoCancelarAssinaturaPort).marcarCancelarAssinatura(documentoA);
        verify(marcarDocumentoCancelarAssinaturaPort).marcarCancelarAssinatura(documentoB);
        verify(assinaturaRepository).remover(documentoA);
        verify(assinaturaRepository).remover(documentoB);
    }

    @Test
    void deveIgnorarDocumentoNaoAssinadoSemChamarCancelamento() {
        UUID documentoId = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoId)).thenReturn(false);

        useCase.cancelarAssinatura(List.of(documentoId));

        verify(marcarDocumentoCancelarAssinaturaPort, never()).marcarCancelarAssinatura(documentoId);
        verify(assinaturaRepository, never()).remover(documentoId);
        verify(assinaturaRepository).verificarExistencia(documentoId);
    }

    @Test
    void deveTratarComoNoOpQuandoDocumentoJaTiverSidoCanceladoConcorrentemente() {
        UUID documentoId = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoId)).thenReturn(true, false);
        doThrow(new DocumentoParaCancelarAssinaturaInvalidoException("Documento com status ATIVO não pode ter a assinatura cancelada"))
                .when(marcarDocumentoCancelarAssinaturaPort)
                .marcarCancelarAssinatura(documentoId);

        useCase.cancelarAssinatura(List.of(documentoId));

        verify(marcarDocumentoCancelarAssinaturaPort).marcarCancelarAssinatura(documentoId);
        verify(assinaturaRepository, times(2)).verificarExistencia(documentoId);
        verify(assinaturaRepository, never()).remover(documentoId);
    }

    @Test
    void devePropagarDocumentoInvalidoQuandoAssinaturaContinuarPersistida() {
        UUID documentoId = UUID.randomUUID();

        when(assinaturaRepository.verificarExistencia(documentoId)).thenReturn(true, true);
        doThrow(new DocumentoParaCancelarAssinaturaInvalidoException("Documento com status ARQUIVADO não pode ter a assinatura cancelada"))
                .when(marcarDocumentoCancelarAssinaturaPort)
                .marcarCancelarAssinatura(documentoId);

        DocumentoParaCancelarAssinaturaInvalidoException exception = assertThrows(
                DocumentoParaCancelarAssinaturaInvalidoException.class,
                () -> useCase.cancelarAssinatura(List.of(documentoId))
        );

        assertEquals("Documento com status ARQUIVADO não pode ter a assinatura cancelada", exception.getMessage());
        verify(marcarDocumentoCancelarAssinaturaPort).marcarCancelarAssinatura(documentoId);
        verify(assinaturaRepository, times(2)).verificarExistencia(documentoId);
        verify(assinaturaRepository, never()).remover(documentoId);
    }
}
