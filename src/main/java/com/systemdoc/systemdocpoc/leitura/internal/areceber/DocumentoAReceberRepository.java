package com.systemdoc.systemdocpoc.leitura.internal.areceber;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class DocumentoAReceberRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<DocumentoAReceber> buscarPorUnidade(UUID unidadeDestinoId) {
        String sql =
                """
                with ultima_tramitacao as (
                    select t.id,
                           t.documento_id,
                           t.unidade_destino_id,
                           t.status_recebimento,
                           row_number() over (
                               partition by t.documento_id
                               order by t.tramitado_em desc, t.id desc
                           ) as ordem
                    from tramitacoes t
                )
                select t.id as tramitacaoId
                      ,d.id as documentoId
                      ,d.protocolo
                      ,d.titulo
                      ,d.tipo
                      ,d.status
                from ultima_tramitacao t
                         inner join documentos d on d.id = t.documento_id
                where    t.ordem = 1
                and      t.status_recebimento = 'PENDENTE_RECEBIMENTO'
                and      t.unidade_destino_id = ?
                and      d.unidade_atual_id = ?
                and      d.status <> 'ARQUIVADO'
                order by d.criado_em desc
                """;
        return jdbcTemplate.query(sql, new DocumentoAReceberRowMapper(), unidadeDestinoId, unidadeDestinoId);
    }
}
