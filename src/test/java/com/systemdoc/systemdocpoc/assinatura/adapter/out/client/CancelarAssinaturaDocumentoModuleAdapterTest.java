package com.systemdoc.systemdocpoc.assinatura.adapter.out.client;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaInvalidoException;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaApi;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaNaoEncontradoException;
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
class CancelarAssinaturaDocumentoModuleAdapterTest {

    @Mock
    private DocumentoCancelarAssinaturaApi documentoCancelarAssinaturaApi;

    @InjectMocks
    private CancelarAssinaturaDocumentoModuleAdapter adapter;

    @Test
    void deveTraduzirExcecaoDoModuloDocumentoParaExcecaoDoModuloAssinatura() {
        UUID documentoId = UUID.randomUUID();
        doThrow(new DocumentoCancelarAssinaturaNaoEncontradoException(documentoId))
                .when(documentoCancelarAssinaturaApi)
                .marcarCancelarAssinatura(documentoId);

        DocumentoParaCancelarAssinaturaNaoEncontradoException exception = assertThrows(
                DocumentoParaCancelarAssinaturaNaoEncontradoException.class,
                () -> adapter.marcarCancelarAssinatura(documentoId)
        );

        assertEquals("Documento não encontrado: " + documentoId, exception.getMessage());
    }

    @Test
    void deveDelegarCancelamentoAoModuloDocumentoQuandoDocumentoExistir() {
        UUID documentoId = UUID.randomUUID();

        adapter.marcarCancelarAssinatura(documentoId);

        verify(documentoCancelarAssinaturaApi).marcarCancelarAssinatura(documentoId);
    }

    @Test
    void deveTraduzirDocumentoInvalidoDoModuloDocumento() {
        UUID documentoId = UUID.randomUUID();
        doThrow(new DocumentoCancelarAssinaturaInvalidaException("Documento com status ATIVO não pode ter a assinatura cancelada"))
                .when(documentoCancelarAssinaturaApi)
                .marcarCancelarAssinatura(documentoId);

        DocumentoParaCancelarAssinaturaInvalidoException exception = assertThrows(
                DocumentoParaCancelarAssinaturaInvalidoException.class,
                () -> adapter.marcarCancelarAssinatura(documentoId)
        );

        assertEquals("Documento com status ATIVO não pode ter a assinatura cancelada", exception.getMessage());
    }
}
