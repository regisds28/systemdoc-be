package com.systemdoc.systemdocpoc.leitura.internal.areatrabalho;

import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
@Tag("integration")
class DocumentoAreaTrabalhoRepositoryTest extends PostgresIntegrationTest {

    @Autowired
    private DocumentoAreaTrabalhoRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deveListarDocumentoUmaUnicaVezMesmoComHistoricoRecebido() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();
        UUID documentoId = UUID.randomUUID();

        inserirUnidade(unidadeOrigemId, "UO", "Unidade Origem");
        inserirUnidade(unidadeDestinoId, "UD", "Unidade Destino");
        inserirDocumento(documentoId, "PROC-001", "Documento assinado", "OFICIO", "ASSINADO", unidadeOrigemId);

        inserirTramitacao(UUID.randomUUID(), documentoId, unidadeOrigemId, unidadeDestinoId, "RECEBIDA", "2026-03-01T10:00:00Z");
        inserirTramitacao(UUID.randomUUID(), documentoId, unidadeDestinoId, unidadeOrigemId, "RECEBIDA", "2026-03-02T10:00:00Z");

        List<DocumentoAreaTrabalho> resultados = repository.buscarPorUnidade(unidadeOrigemId);

        assertEquals(1, resultados.size());
        assertEquals(documentoId, resultados.getFirst().documentoId());
        assertEquals("ASSINADO", resultados.getFirst().status());
    }

    @Test
    void naoDeveListarDocumentoQuandoUltimaTramitacaoEstaPendente() {
        UUID unidadeId = UUID.randomUUID();
        UUID outraUnidadeId = UUID.randomUUID();
        UUID documentoId = UUID.randomUUID();

        inserirUnidade(unidadeId, "UA", "Unidade Atual");
        inserirUnidade(outraUnidadeId, "UB", "Outra Unidade");
        inserirDocumento(documentoId, "PROC-002", "Documento pendente", "MEMO", "ATIVO", unidadeId);

        inserirTramitacao(UUID.randomUUID(), documentoId, unidadeId, outraUnidadeId, "RECEBIDA", "2026-03-01T10:00:00Z");
        inserirTramitacao(UUID.randomUUID(), documentoId, outraUnidadeId, unidadeId, "PENDENTE_RECEBIMENTO", "2026-03-03T10:00:00Z");

        List<DocumentoAreaTrabalho> resultados = repository.buscarPorUnidade(unidadeId);

        assertEquals(0, resultados.size());
    }

    private void inserirUnidade(UUID id, String sigla, String nome) {
        jdbcTemplate.update(
                "insert into unidades_tramitadoras (id, sigla, nome, ativa, criada_em) values (?, ?, ?, ?, ?)",
                id, sigla, nome, true, OffsetDateTime.parse("2026-03-01T00:00:00Z")
        );
    }

    private void inserirDocumento(UUID id, String protocolo, String titulo, String tipo, String status, UUID unidadeAtualId) {
        OffsetDateTime agora = OffsetDateTime.parse("2026-03-01T09:00:00Z");
        jdbcTemplate.update(
                """
                insert into documentos (id, protocolo, titulo, tipo, conteudo, status, unidade_atual_id, criado_em, atualizado_em)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                id, protocolo, titulo, tipo, "conteudo", status, unidadeAtualId, agora, agora
        );
    }

    private void inserirTramitacao(UUID id,
                                   UUID documentoId,
                                   UUID unidadeOrigemId,
                                   UUID unidadeDestinoId,
                                   String statusRecebimento,
                                   String tramitadoEm) {
        jdbcTemplate.update(
                """
                insert into tramitacoes (
                    id, documento_id, unidade_origem_id, unidade_destino_id, despachante, despacho,
                    status_recebimento, tramitado_em, recebido_em, recusado_em, justificativa_recusa
                ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                id,
                documentoId,
                unidadeOrigemId,
                unidadeDestinoId,
                "Servidor",
                "Despacho",
                statusRecebimento,
                OffsetDateTime.parse(tramitadoEm),
                "RECEBIDA".equals(statusRecebimento) ? OffsetDateTime.parse(tramitadoEm).plusHours(1) : null,
                "RECUSADA".equals(statusRecebimento) ? OffsetDateTime.parse(tramitadoEm).plusHours(1) : null,
                "RECUSADA".equals(statusRecebimento) ? "Motivo" : null
        );
    }
}
