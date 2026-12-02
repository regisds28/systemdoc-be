package com.systemdoc.systemdocpoc.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Tag("integration")
class ApiWorkflowIntegrationTest extends PostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    private final ObjectMapper objectMapper = new JsonMapper();

    @Test
    void deveExecutarFluxoPrincipalComSucesso() throws Exception {
        UUID unidadeOrigemId = cadastrarUnidade("GAB", "Gabinete");
        UUID unidadeDestinoId = cadastrarUnidade("ARQ", "Arquivo");
        UUID documentoId = protocolarDocumento(unidadeOrigemId, "PROC-401");

        mockMvc.perform(get("/documentos/{documentoId}", documentoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentoId").value(documentoId.toString()))
                .andExpect(jsonPath("$.titulo").value("Documento de teste"))
                .andExpect(jsonPath("$.conteudo").value("Conteudo inicial"));

        mockMvc.perform(patch("/documentos/{documentoId}", documentoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Documento atualizado",
                                  "tipo": "MEMO",
                                  "conteudo": "Conteudo atualizado"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentoId").value(documentoId.toString()))
                .andExpect(jsonPath("$.titulo").value("Documento atualizado"))
                .andExpect(jsonPath("$.tipo").value("MEMO"));
        sincronizarPersistencia();

        mockMvc.perform(post("/assinaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIds": ["%s"]
                                }
                                """.formatted(documentoId)))
                .andExpect(status().isNoContent());
        sincronizarPersistencia();

        UUID tramitacaoId = registrarTramitacao(documentoId, unidadeOrigemId, unidadeDestinoId);

        mockMvc.perform(get("/documentos/unidades/{unidadeId}/enviados", unidadeOrigemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentoId").value(documentoId.toString()))
                .andExpect(jsonPath("$[0].status").value("PENDENTE_RECEBIMENTO"));

        mockMvc.perform(get("/documentos/unidades/{unidadeId}/pendentes-recebimento", unidadeDestinoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentoId").value(documentoId.toString()));

        mockMvc.perform(patch("/tramitacoes/{tramitacaoId}/recebimentos", tramitacaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tramitacaoId.toString()))
                .andExpect(jsonPath("$.statusRecebimento").value("RECEBIDA"));
        sincronizarPersistencia();

        mockMvc.perform(get("/documentos/unidades/{unidadeId}/ativos", unidadeDestinoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentoId").value(documentoId.toString()))
                .andExpect(jsonPath("$[0].status").value("ASSINADO"));

        mockMvc.perform(patch("/documentos/{documentoId}/arquivar", documentoId))
                .andExpect(status().isNoContent());
        sincronizarPersistencia();

        mockMvc.perform(get("/documentos/unidades/{unidadeId}/arquivados", unidadeDestinoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentoId").value(documentoId.toString()))
                .andExpect(jsonPath("$[0].status").value("ARQUIVADO"));

        mockMvc.perform(get("/unidades-tramitadoras/{unidadeId}", unidadeOrigemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(unidadeOrigemId.toString()))
                .andExpect(jsonPath("$.sigla").value("GAB"));

        mockMvc.perform(get("/unidades-tramitadoras")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void deveRecusarTramitacaoERecolocarDocumentoNaOrigem() throws Exception {
        UUID unidadeOrigemId = cadastrarUnidade("FIN", "Financeiro");
        UUID unidadeDestinoId = cadastrarUnidade("JUR", "Juridico");
        UUID documentoId = protocolarDocumento(unidadeOrigemId, "PROC-402");
        UUID tramitacaoId = registrarTramitacao(documentoId, unidadeOrigemId, unidadeDestinoId);

        mockMvc.perform(patch("/tramitacoes/{tramitacaoId}/recusas", tramitacaoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "justificativaRecusa": "Documento incompleto"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tramitacaoId.toString()))
                .andExpect(jsonPath("$.statusRecebimento").value("RECUSADA"))
                .andExpect(jsonPath("$.justificativaRecusa").value("Documento incompleto"));
        sincronizarPersistencia();

        mockMvc.perform(get("/documentos/unidades/{unidadeId}/ativos", unidadeOrigemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentoId").value(documentoId.toString()));

        mockMvc.perform(get("/documentos/unidades/{unidadeId}/enviados", unidadeOrigemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("RECUSADA"));
    }

    @Test
    void naoDeveArquivarDocumentoComTramitacaoPendenteEDeveManteloNaFilaDeRecebimento() throws Exception {
        UUID unidadeOrigemId = cadastrarUnidade("CMP", "Compras");
        UUID unidadeDestinoId = cadastrarUnidade("ALM", "Almoxarifado");
        UUID documentoId = protocolarDocumento(unidadeOrigemId, "PROC-403");

        registrarTramitacao(documentoId, unidadeOrigemId, unidadeDestinoId);

        mockMvc.perform(patch("/documentos/{documentoId}/arquivar", documentoId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Documento com tramitação pendente não pode ser arquivado"));

        mockMvc.perform(get("/documentos/unidades/{unidadeId}/pendentes-recebimento", unidadeDestinoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentoId").value(documentoId.toString()))
                .andExpect(jsonPath("$[0].status").value("ATIVO"));
    }

    private UUID cadastrarUnidade(String sigla, String nome) throws Exception {
        MvcResult result = mockMvc.perform(post("/unidades-tramitadoras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sigla": "%s",
                                  "nome": "%s"
                                }
                                """.formatted(sigla, nome)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();

        sincronizarPersistencia();
        return extrairUuid(result, "id");
    }

    private UUID protocolarDocumento(UUID unidadeId, String protocolo) throws Exception {
        MvcResult result = mockMvc.perform(post("/documentos")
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
                .andExpect(header().exists("Location"))
                .andReturn();

        sincronizarPersistencia();
        return extrairUuid(result, "documentoId");
    }

    private UUID registrarTramitacao(UUID documentoId, UUID unidadeOrigemId, UUID unidadeDestinoId) throws Exception {
        MvcResult result = mockMvc.perform(post("/tramitacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoId": "%s",
                                  "unidadeOrigemId": "%s",
                                  "unidadeDestinoId": "%s",
                                  "despachante": "Servidor",
                                  "despacho": "Encaminhamento"
                                }
                                """.formatted(documentoId, unidadeOrigemId, unidadeDestinoId)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();

        sincronizarPersistencia();
        return extrairUuid(result, "id");
    }

    private UUID extrairUuid(MvcResult result, String fieldName) throws Exception {
        JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(jsonNode.get(fieldName).asText());
    }

    private void sincronizarPersistencia() {
        entityManager.flush();
        entityManager.clear();
    }
}
