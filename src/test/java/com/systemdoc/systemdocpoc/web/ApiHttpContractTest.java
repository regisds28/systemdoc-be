package com.systemdoc.systemdocpoc.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Tag("integration")
class ApiHttpContractTest extends PostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveRetornarProblemDetail400QuandoDocumentoForInvalido() throws Exception {
        UUID documentoId = UUID.randomUUID();

        mockMvc.perform(patch("/documentos/{documentoId}", documentoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": " ",
                                  "tipo": "OFICIO",
                                  "conteudo": "conteudo valido"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("título é obrigatório"));
    }

    @Test
    void deveRetornarProblemDetail400QuandoTramitacaoForInvalida() throws Exception {
        mockMvc.perform(post("/tramitacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoId": "%s",
                                  "unidadeOrigemId": "%s",
                                  "unidadeDestinoId": "%s",
                                  "despachante": " ",
                                  "despacho": "Despacho valido"
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("despachante é obrigatório"));
    }

    @Test
    void deveRetornarProblemDetail400QuandoDespachoDaTramitacaoForVazio() throws Exception {
        mockMvc.perform(post("/tramitacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoId": "%s",
                                  "unidadeOrigemId": "%s",
                                  "unidadeDestinoId": "%s",
                                  "despachante": "Servidor",
                                  "despacho": " "
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("despacho é obrigatório"));
    }

    @Test
    void deveRetornarProblemDetail400QuandoDocumentoJaPossuirTramitacaoPendente() throws Exception {
        UUID unidadeOrigemId = cadastrarUnidade("TPA400", "Unidade Origem Pendente");
        UUID unidadeDestinoAId = cadastrarUnidade("TPB400", "Unidade Destino A");
        UUID unidadeDestinoBId = cadastrarUnidade("TPC400", "Unidade Destino B");
        UUID documentoId = protocolarDocumento(unidadeOrigemId, "PROC-TRAM-PENDENTE");

        registrarTramitacao(documentoId, unidadeOrigemId, unidadeDestinoAId, "Servidor A", "Despacho A")
                .andExpect(status().isCreated());

        registrarTramitacao(documentoId, unidadeOrigemId, unidadeDestinoBId, "Servidor B", "Despacho B")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Documento já possui tramitação pendente."));
    }

    @Test
    void deveRetornarProblemDetail400QuandoParametrosDePaginacaoForemInvalidos() throws Exception {
        mockMvc.perform(get("/unidades-tramitadoras")
                        .param("page", "-1")
                        .param("size", "20"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("page deve ser maior ou igual a zero"));
    }

    @Test
    void deveRetornarProblemDetail404QuandoTramitacaoNaoForEncontrada() throws Exception {
        UUID tramitacaoId = UUID.randomUUID();

        mockMvc.perform(patch("/tramitacoes/{tramitacaoId}/recebimentos", tramitacaoId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail", containsString(tramitacaoId.toString())));
    }

    @Test
    void deveRetornarProblemDetail404QuandoUnidadeNaoForEncontrada() throws Exception {
        UUID unidadeId = UUID.randomUUID();

        mockMvc.perform(get("/unidades-tramitadoras/{unidadeId}", unidadeId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Unidade não encontrada: " + unidadeId));
    }

    @Test
    void deveRetornarProblemDetail404QuandoDocumentoNaoForEncontrado() throws Exception {
        UUID documentoId = UUID.randomUUID();

        mockMvc.perform(get("/documentos/{documentoId}", documentoId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Documento não encontrado: " + documentoId));
    }

    @Test
    void deveRetornarProblemDetail400QuandoRequisicaoDeAssinaturaForInvalida() throws Exception {
        mockMvc.perform(post("/assinaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIds": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("A lista de documentos não pode estar vazia"));
    }

    @Test
    void deveRetornarProblemDetail404QuandoDocumentoDaAssinaturaNaoForEncontrado() throws Exception {
        UUID documentoId = UUID.randomUUID();

        mockMvc.perform(post("/assinaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIds": ["%s"]
                                }
                                """.formatted(documentoId)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Documento não encontrado: " + documentoId));
    }

    @Test
    void deveRetornarProblemDetail400QuandoDocumentoArquivadoForAssinadoNovamente() throws Exception {
        UUID unidadeId = cadastrarUnidade("ARQ400", "Arquivo 400");
        UUID documentoId = protocolarDocumento(unidadeId, "PROC-400");

        mockMvc.perform(patch("/documentos/{documentoId}/arquivar", documentoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/assinaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIds": ["%s"]
                                }
                                """.formatted(documentoId)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Documento com status ARQUIVADO não pode ser assinado"));
    }

    private UUID cadastrarUnidade(String sigla, String nome) throws Exception {
        String response = mockMvc.perform(post("/unidades-tramitadoras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sigla": "%s",
                                  "nome": "%s"
                                }
                                """.formatted(sigla, nome)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return UUID.fromString(new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asText());
    }

    private UUID protocolarDocumento(UUID unidadeId, String protocolo) throws Exception {
        String response = mockMvc.perform(post("/documentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "protocolo": "%s",
                                  "titulo": "Documento de teste",
                                  "tipo": "OFICIO",
                                  "conteudo": "Conteudo inicial",
                                  "unidadeAtualId": "%s"
                                }
                                """.formatted(protocolo, unidadeId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return UUID.fromString(new ObjectMapper().readTree(response).get("documentoId").asText());
    }

    private org.springframework.test.web.servlet.ResultActions registrarTramitacao(UUID documentoId,
                                                                                   UUID unidadeOrigemId,
                                                                                   UUID unidadeDestinoId,
                                                                                   String despachante,
                                                                                   String despacho) throws Exception {
        return mockMvc.perform(post("/tramitacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "documentoId": "%s",
                          "unidadeOrigemId": "%s",
                          "unidadeDestinoId": "%s",
                          "despachante": "%s",
                          "despacho": "%s"
                        }
                        """.formatted(documentoId, unidadeOrigemId, unidadeDestinoId, despachante, despacho)));
    }
}
