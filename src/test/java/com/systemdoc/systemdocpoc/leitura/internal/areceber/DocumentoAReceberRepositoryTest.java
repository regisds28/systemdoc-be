package com.systemdoc.systemdocpoc.leitura.internal.areceber;

import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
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
class DocumentoAReceberRepositoryTest extends PostgresIntegrationTest {

    @Autowired
    private DocumentoAReceberRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deveListarSomentePendenciasDaUltimaTramitacaoDaUnidadeAtual() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();

        UUID documentoValidoId = UUID.randomUUID();
        UUID tramitacaoValidaId = UUID.randomUUID();
        UUID documentoOutraUnidadeId = UUID.randomUUID();
        UUID documentoArquivadoId = UUID.randomUUID();

        inserirUnidade(unidadeOrigemId, "UO", "Origem");
        inserirUnidade(unidadeDestinoId, "UD", "Destino");

        inserirDocumento(documentoValidoId, "PROC-101", "Documento valido", "OFICIO", "ATIVO", unidadeDestinoId);
        inserirTramitacao(tramitacaoValidaId, documentoValidoId, unidadeOrigemId, unidadeDestinoId, "PENDENTE_RECEBIMENTO", "2026-03-05T10:00:00Z");

        inserirDocumento(documentoOutraUnidadeId, "PROC-102", "Documento inconsistente", "MEMO", "ATIVO", unidadeOrigemId);
        inserirTramitacao(UUID.randomUUID(), documentoOutraUnidadeId, unidadeOrigemId, unidadeDestinoId, "PENDENTE_RECEBIMENTO", "2026-03-05T11:00:00Z");

        inserirDocumento(documentoArquivadoId, "PROC-103", "Documento arquivado", "REL", "ARQUIVADO", unidadeDestinoId);
        inserirTramitacao(UUID.randomUUID(), documentoArquivadoId, unidadeOrigemId, unidadeDestinoId, "PENDENTE_RECEBIMENTO", "2026-03-05T12:00:00Z");

        List<DocumentoAReceber> resultados = repository.buscarPorUnidade(unidadeDestinoId);

        assertEquals(1, resultados.size());
        assertEquals(documentoValidoId, resultados.getFirst().documentoId());
        assertEquals(tramitacaoValidaId, resultados.getFirst().tramitacaoId());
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
