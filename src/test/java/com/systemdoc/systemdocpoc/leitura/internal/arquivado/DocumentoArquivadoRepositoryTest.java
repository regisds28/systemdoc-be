package com.systemdoc.systemdocpoc.leitura.internal.arquivado;

import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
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
class DocumentoArquivadoRepositoryTest extends PostgresIntegrationTest {

    @Autowired
    private DocumentoArquivadoRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deveListarSomenteDocumentosArquivadosDaUnidadeInformada() {
        UUID unidadeId = UUID.randomUUID();
        UUID outraUnidadeId = UUID.randomUUID();
        UUID documentoArquivadoId = UUID.randomUUID();

        inserirUnidade(unidadeId, "ARQ", "Arquivo");
        inserirUnidade(outraUnidadeId, "GAB", "Gabinete");

        inserirDocumento(documentoArquivadoId, "PROC-301", "Documento arquivado", "REL", "ARQUIVADO", unidadeId);
        inserirDocumento(UUID.randomUUID(), "PROC-302", "Documento ativo", "OFICIO", "ATIVO", unidadeId);
        inserirDocumento(UUID.randomUUID(), "PROC-303", "Documento outra unidade", "MEMO", "ARQUIVADO", outraUnidadeId);

        List<DocumentoArquivado> resultados = repository.buscarPorUnidade(unidadeId);

        assertEquals(1, resultados.size());
        assertEquals(documentoArquivadoId, resultados.getFirst().documentoId());
        assertEquals("ARQUIVADO", resultados.getFirst().status());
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
}
