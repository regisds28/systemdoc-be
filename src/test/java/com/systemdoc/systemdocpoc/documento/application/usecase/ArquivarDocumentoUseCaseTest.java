package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoTramitacaoModulePort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.DocumentoStatus;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoArquivamentoNaoPermitidoException;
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
class ArquivarDocumentoUseCaseTest {

    @Mock
    private BuscarDocumentoPort buscarDocumentoPort;

    @Mock
    private DocumentoRepositoryPort documentoRepository;

    @Mock
    private DocumentoTramitacaoModulePort documentoTramitacaoModulePort;

    @InjectMocks
    private ArquivarDocumentoUseCase useCase;

    @Test
    void deveArquivarDocumentoSemTramitacaoPendente() {
        UUID documentoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-1", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);
        when(documentoTramitacaoModulePort.verificarTramitacaoPendenteDeAceite(documentoId)).thenReturn(false);
        when(documentoRepository.registrar(any(Documento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.arquivar(documentoId);

        ArgumentCaptor<Documento> captor = ArgumentCaptor.forClass(Documento.class);
        verify(documentoRepository).registrar(captor.capture());
        assertEquals(DocumentoStatus.ARQUIVADO, captor.getValue().getStatus());
    }

    @Test
    void naoDeveArquivarDocumentoComTramitacaoPendente() {
        UUID documentoId = UUID.randomUUID();
        Documento documento = new Documento("PROC-2", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);
        when(documentoTramitacaoModulePort.verificarTramitacaoPendenteDeAceite(documentoId)).thenReturn(true);

        assertThrows(DocumentoArquivamentoNaoPermitidoException.class, () -> useCase.arquivar(documentoId));

        verify(documentoRepository, never()).registrar(any(Documento.class));
        assertEquals(DocumentoStatus.ATIVO, documento.getStatus());
    }
}
