package com.systemdoc.systemdocpoc.unidade.adapter.in.controller;

import com.systemdoc.systemdocpoc.unidade.application.port.in.BuscarUnidadeTramitadoraPort;
import com.systemdoc.systemdocpoc.unidade.application.port.in.CadastrarUnidadeTramitadoraPort;
import com.systemdoc.systemdocpoc.unidade.application.port.in.ListarUnidadesTramitadorasAtivasPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.exception.UnidadeSiglaDuplicadaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class UnidadeTramitadoraControllerAdviceTest {

    @Mock
    private CadastrarUnidadeTramitadoraPort cadastrarUnidadeTramitadoraPort;

    @Mock
    private BuscarUnidadeTramitadoraPort buscarUnidadeTramitadoraPort;

    @Mock
    private ListarUnidadesTramitadorasAtivasPort listarUnidadesTramitadorasAtivasPort;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UnidadeTramitadoraController controller = new UnidadeTramitadoraController(
                cadastrarUnidadeTramitadoraPort,
                buscarUnidadeTramitadoraPort,
                listarUnidadesTramitadorasAtivasPort
        );

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new UnidadeTramitadoraControllerAdvice())
                .build();
    }

    @Test
    void deveRetornar409QuandoSiglaJaExistir() throws Exception {
        when(cadastrarUnidadeTramitadoraPort.cadastrar(anyString(), anyString()))
                .thenThrow(new UnidadeSiglaDuplicadaException("GAB"));

        mockMvc.perform(post("/unidades-tramitadoras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sigla": "GAB",
                                  "nome": "Gabinete"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Conflito"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Já existe unidade com sigla: GAB"));
    }
}
