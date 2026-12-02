package com.systemdoc.systemdocpoc.assinatura.adapter.out.client;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaInvalidoException;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaApi;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaNaoEncontradoException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class AssinaturaDocumentoModuleAdapterTest {

    @Mock
    private DocumentoAssinaturaApi documentoAssinaturaApi;

    @InjectMocks
    private AssinaturaDocumentoModuleAdapter adapter;

    @Test
    void deveTraduzirExcecaoDoModuloDocumentoParaExcecaoDoModuloAssinatura() {
        UUID documentoId = UUID.randomUUID();
        doThrow(new DocumentoAssinaturaNaoEncontradoException(documentoId))
                .when(documentoAssinaturaApi)
                .marcarAssinado(documentoId);

        DocumentoParaAssinaturaNaoEncontradoException exception = assertThrows(
                DocumentoParaAssinaturaNaoEncontradoException.class,
                () -> adapter.marcarAssinado(documentoId)
        );

        assertEquals("Documento não encontrado: " + documentoId, exception.getMessage());
    }

    @Test
    void deveDelegarMarcacaoAoModuloDocumentoQuandoDocumentoExistir() {
        UUID documentoId = UUID.randomUUID();

        adapter.marcarAssinado(documentoId);

        verify(documentoAssinaturaApi).marcarAssinado(documentoId);
    }

    @Test
    void deveTraduzirDocumentoInvalidoDoModuloDocumento() {
        UUID documentoId = UUID.randomUUID();
        doThrow(new DocumentoAssinaturaInvalidaException("Documento com status ARQUIVADO não pode ser assinado"))
                .when(documentoAssinaturaApi)
                .marcarAssinado(documentoId);

        DocumentoParaAssinaturaInvalidoException exception = assertThrows(
                DocumentoParaAssinaturaInvalidoException.class,
                () -> adapter.marcarAssinado(documentoId)
        );

        assertEquals("Documento com status ARQUIVADO não pode ser assinado", exception.getMessage());
    }
}
