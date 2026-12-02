package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoMesmaUnidadeException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoUnidadeDestinoInvalidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoUnidadeOrigemInvalidaException;
import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRecusadaEvent;
import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRegistradaEvent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class RegistrarTramitacaoDocumentoUseCaseTest {

    @Mock
    private BuscarDocumentoPort buscarDocumentoPort;

    @Mock
    private DocumentoRepositoryPort documentoRepositoryPort;

    @InjectMocks
    private RegistrarTramitacaoDocumentoUseCase useCase;

    @Test
    void deveRegistrarEnvioMovendoDocumentoParaUnidadeDestino() {
        UUID documentoId = UUID.randomUUID();
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-1", "Titulo", "OFICIO", "Conteudo", unidadeOrigemId);
        documento.setId(documentoId);

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);
        when(documentoRepositoryPort.registrar(any(Documento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.onTramitacaoRegistrada(new TramitacaoRegistradaEvent(documentoId, unidadeOrigemId, unidadeDestinoId));

        ArgumentCaptor<Documento> captor = ArgumentCaptor.forClass(Documento.class);
        verify(documentoRepositoryPort).registrar(captor.capture());
        assertEquals(unidadeDestinoId, captor.getValue().getUnidadeAtualId());
    }

    @Test
    void naoDeveRegistrarEnvioQuandoDocumentoNaoEstiverNaUnidadeOrigem() {
        UUID documentoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-2", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);

        assertThrows(DocumentoUnidadeOrigemInvalidaException.class,
                () -> useCase.onTramitacaoRegistrada(new TramitacaoRegistradaEvent(documentoId, UUID.randomUUID(), UUID.randomUUID())));

        verify(documentoRepositoryPort, never()).registrar(any(Documento.class));
    }

    @Test
    void naoDeveRegistrarEnvioQuandoOrigemEDestinoForemIguais() {
        UUID documentoId = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        Documento documento = new Documento("PROC-3", "Titulo", "OFICIO", "Conteudo", unidadeId);

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);

        assertThrows(DocumentoMesmaUnidadeException.class,
                () -> useCase.onTramitacaoRegistrada(new TramitacaoRegistradaEvent(documentoId, unidadeId, unidadeId)));
    }

    @Test
    void deveRegistrarRecusaMovendoDocumentoDeVoltaParaOrigem() {
        UUID documentoId = UUID.randomUUID();
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-4", "Titulo", "OFICIO", "Conteudo", unidadeDestinoId);

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);
        when(documentoRepositoryPort.registrar(any(Documento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.onTramitacaoRecusada(new TramitacaoRecusadaEvent(documentoId, unidadeOrigemId, unidadeDestinoId));

        ArgumentCaptor<Documento> captor = ArgumentCaptor.forClass(Documento.class);
        verify(documentoRepositoryPort).registrar(captor.capture());
        assertEquals(unidadeOrigemId, captor.getValue().getUnidadeAtualId());
    }

    @Test
    void naoDeveRegistrarRecusaQuandoDocumentoNaoEstiverNaUnidadeDestino() {
        UUID documentoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-5", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);

        assertThrows(DocumentoUnidadeDestinoInvalidaException.class,
                () -> useCase.onTramitacaoRecusada(new TramitacaoRecusadaEvent(documentoId, UUID.randomUUID(), UUID.randomUUID())));

        verify(documentoRepositoryPort, never()).registrar(any(Documento.class));
    }
}
