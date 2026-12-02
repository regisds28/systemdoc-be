package com.systemdoc.systemdocpoc.documento.adapter.in.web;

import com.systemdoc.systemdocpoc.documento.application.port.in.ArquivarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.ConsultarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.EditarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.ProtocolarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoProtocoloDuplicadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class DocumentoControllerAdviceTest {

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

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new DocumentoControllerAdvice())
                .build();
    }

    @Test
    void deveRetornar409QuandoProtocoloJaExistir() throws Exception {
        when(protocolarDocumentoPort.protocolar(any()))
                .thenThrow(new DocumentoProtocoloDuplicadoException("PROC-001"));

        mockMvc.perform(post("/documentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "protocolo": "PROC-001",
                                  "titulo": "Documento",
                                  "tipo": "OFICIO",
                                  "conteudo": "Conteudo",
                                  "unidadeAtualId": "%s"
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Conflito"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Já existe documento com protocolo: PROC-001"));
    }
}
