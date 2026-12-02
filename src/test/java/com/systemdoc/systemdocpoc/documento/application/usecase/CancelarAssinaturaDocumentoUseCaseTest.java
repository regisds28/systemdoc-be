package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoNaoEncontradoException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class CancelarAssinaturaDocumentoUseCaseTest {

    @Mock
    private BuscarDocumentoPort buscarDocumentoPort;

    @Mock
    private DocumentoRepositoryPort documentoRepository;

    @InjectMocks
    private CancelarAssinaturaDocumentoUseCase useCase;

    @Test
    void deveTraduzirExcecaoDeDominioParaExcecaoDaApi() {
        UUID documentoId = UUID.randomUUID();
        when(buscarDocumentoPort.buscar(documentoId)).thenThrow(new DocumentoNaoEncontradoException(documentoId));

        DocumentoCancelarAssinaturaNaoEncontradoException exception = assertThrows(
                DocumentoCancelarAssinaturaNaoEncontradoException.class,
                () -> useCase.marcarCancelarAssinatura(documentoId)
        );

        assertEquals("Documento não encontrado: " + documentoId, exception.getMessage());
        verify(documentoRepository, never()).registrar(org.mockito.ArgumentMatchers.any(Documento.class));
    }

    @Test
    void deveTraduzirDocumentoInvalidoParaExcecaoDaApi() {
        UUID documentoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-1", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);

        DocumentoCancelarAssinaturaInvalidaException exception = assertThrows(
                DocumentoCancelarAssinaturaInvalidaException.class,
                () -> useCase.marcarCancelarAssinatura(documentoId)
        );

        assertEquals("Documento com status ATIVO não pode ter a assinatura cancelada", exception.getMessage());
        verify(documentoRepository, never()).registrar(org.mockito.ArgumentMatchers.any(Documento.class));
    }

    @Test
    void deveCancelarAssinaturaDeDocumentoAssinado() {
        UUID documentoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-2", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        documento.marcarAssinado();

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);

        useCase.marcarCancelarAssinatura(documentoId);

        verify(documentoRepository).registrar(documento);
    }
}
