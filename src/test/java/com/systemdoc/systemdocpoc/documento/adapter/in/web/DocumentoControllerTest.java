package com.systemdoc.systemdocpoc.documento.adapter.in.web;

import com.systemdoc.systemdocpoc.documento.adapter.in.web.dto.DocumentoResponse;
import com.systemdoc.systemdocpoc.documento.application.port.in.ArquivarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.ConsultarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.EditarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.ProtocolarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.DocumentoStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class DocumentoControllerTest {

    @Mock
    private ProtocolarDocumentoPort protocolarDocumentoPort;

    @Mock
    private EditarDocumentoPort editarDocumentoPort;

    @Mock
    private ArquivarDocumentoPort arquivarDocumentoPort;

    @Mock
    private BuscarDocumentoPort buscarDocumentoPort;

    @Mock
    private ConsultarDocumentoPort consultarDocumentoPort;

    @Mock
    private DocumentoWebMapper documentoWebMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        DocumentoController controller = new DocumentoController(
                protocolarDocumentoPort,
                editarDocumentoPort,
                arquivarDocumentoPort,
                buscarDocumentoPort,
                consultarDocumentoPort,
                documentoWebMapper
        );

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void deveBuscarDocumentoPorId() throws Exception {
        UUID documentoId = UUID.randomUUID();
        UUID unidadeAtualId = UUID.randomUUID();
        Documento documento = new Documento("PROC-501", "Documento", "OFICIO", "Conteudo", unidadeAtualId);
        documento.setId(documentoId);
        documento.setStatus(DocumentoStatus.ATIVO);
        documento.setCriadoEm(OffsetDateTime.parse("2026-03-12T18:30:00Z"));

        DocumentoResponse response = new DocumentoResponse(
                documentoId,
                "PROC-501",
                "Documento",
                "OFICIO",
                "Conteudo",
                "ATIVO",
                null,
                unidadeAtualId,
                OffsetDateTime.parse("2026-03-12T18:30:00Z")
        );

        when(buscarDocumentoPort.buscar(documentoId)).thenReturn(documento);
        when(documentoWebMapper.toResponse(documento)).thenReturn(response);

        mockMvc.perform(get("/documentos/{documentoId}", documentoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentoId").value(documentoId.toString()))
                .andExpect(jsonPath("$.protocolo").value("PROC-501"))
                .andExpect(jsonPath("$.titulo").value("Documento"))
                .andExpect(jsonPath("$.conteudo").value("Conteudo"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }
}
