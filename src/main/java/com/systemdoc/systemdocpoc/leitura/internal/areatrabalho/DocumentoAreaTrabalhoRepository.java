package com.systemdoc.systemdocpoc.leitura.internal.areatrabalho;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class DocumentoAreaTrabalhoRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<DocumentoAreaTrabalho> buscarPorUnidade(UUID unidadeId) {
        String sql =
                """
                with ultima_tramitacao as (
                    select t.documento_id,
                           t.status_recebimento,
                           row_number() over (
                               partition by t.documento_id
                               order by t.tramitado_em desc, t.id desc
                           ) as ordem
                    from tramitacoes t
                )
                select d.id as documentoId
                      ,d.protocolo
                      ,d.titulo
                      ,d.tipo
                      ,d.status
                from documentos d
                left join ultima_tramitacao ut on ut.documento_id = d.id and ut.ordem = 1
                where d.unidade_atual_id = ?
                and   d.status <> 'ARQUIVADO'
                and   (ut.documento_id is null or ut.status_recebimento <> 'PENDENTE_RECEBIMENTO')
                order by d.criado_em desc
                """;
        return jdbcTemplate.query(sql, new DocumentoAreaTrabalhoRowMapper(), unidadeId);
    }
}
