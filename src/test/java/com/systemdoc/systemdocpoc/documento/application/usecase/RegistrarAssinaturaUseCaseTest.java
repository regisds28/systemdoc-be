package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoAssinaturaNaoPermitidaException;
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
class RegistrarAssinaturaUseCaseTest {

    @Mock
    private BuscarDocumentoPort buscarDocumentoPort;

    @Mock
    private DocumentoRepositoryPort documentoRepository;

    @InjectMocks
    private RegistrarAssinaturaUseCase useCase;

    @Test
    void deveTraduzirExcecaoDeDominioParaExcecaoDaApi() {
        UUID documentoId = UUID.randomUUID();
        when(buscarDocumentoPort.buscar(documentoId)).thenThrow(new DocumentoNaoEncontradoException(documentoId));

        DocumentoAssinaturaNaoEncontradoException exception = assertThrows(
                DocumentoAssinaturaNaoEncontradoException.class,
                () -> useCase.marcarAssinado(documentoId)
        );

        assertEquals("Documento não encontrado: " + documentoId, exception.getMessage());
        verify(documentoRepository, never()).registrar(org.mockito.ArgumentMatchers.any(Documento.class));
    }

    @Test
    void deveTraduzirDocumentoInvalidoParaExcecaoDaApi() {
        UUID documentoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-1", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        documento.arquivar(false);

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);

        DocumentoAssinaturaInvalidaException exception = assertThrows(
                DocumentoAssinaturaInvalidaException.class,
                () -> useCase.marcarAssinado(documentoId)
        );

        assertEquals("Documento com status ARQUIVADO não pode ser assinado", exception.getMessage());
        verify(documentoRepository, never()).registrar(org.mockito.ArgumentMatchers.any(Documento.class));
    }
}
