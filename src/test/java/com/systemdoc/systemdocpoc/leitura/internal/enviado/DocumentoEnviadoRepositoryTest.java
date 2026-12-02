package com.systemdoc.systemdocpoc.leitura.internal.enviado;

import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;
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
class DocumentoEnviadoRepositoryTest extends PostgresIntegrationTest {

    @Autowired
    private DocumentoEnviadoRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deveListarEnviosComStatusDaTramitacao() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoAId = UUID.randomUUID();
        UUID unidadeDestinoBId = UUID.randomUUID();

        UUID documentoPendenteId = UUID.randomUUID();
        UUID documentoRecebidoId = UUID.randomUUID();
        UUID documentoRecusadoId = UUID.randomUUID();

        inserirUnidade(unidadeOrigemId, "UO", "Origem");
        inserirUnidade(unidadeDestinoAId, "UA", "Destino A");
        inserirUnidade(unidadeDestinoBId, "UB", "Destino B");

        inserirDocumento(documentoPendenteId, "PROC-201", "Pendente", "OFICIO", "ARQUIVADO", unidadeDestinoAId);
        inserirDocumento(documentoRecebidoId, "PROC-202", "Recebido", "MEMO", "ATIVO", unidadeDestinoAId);
        inserirDocumento(documentoRecusadoId, "PROC-203", "Recusado", "REL", "ASSINADO", unidadeOrigemId);

        inserirTramitacao(UUID.randomUUID(), documentoPendenteId, unidadeOrigemId, unidadeDestinoAId, "PENDENTE_RECEBIMENTO", "2026-03-05T12:00:00Z");
        inserirTramitacao(UUID.randomUUID(), documentoRecebidoId, unidadeOrigemId, unidadeDestinoAId, "RECEBIDA", "2026-03-05T11:00:00Z");
        inserirTramitacao(UUID.randomUUID(), documentoRecusadoId, unidadeOrigemId, unidadeDestinoBId, "RECUSADA", "2026-03-05T10:00:00Z");

        List<DocumentoEnviado> resultados = repository.buscarPorUnidadeOrigem(unidadeOrigemId);

        assertEquals(3, resultados.size());
        assertEquals("PENDENTE_RECEBIMENTO", resultados.get(0).status());
        assertEquals("RECEBIDA", resultados.get(1).status());
        assertEquals("RECUSADA", resultados.get(2).status());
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
