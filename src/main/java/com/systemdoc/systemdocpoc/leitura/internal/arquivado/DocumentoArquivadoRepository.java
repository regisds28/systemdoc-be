package com.systemdoc.systemdocpoc.leitura.internal.arquivado;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class DocumentoArquivadoRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<DocumentoArquivado> buscarPorUnidade(UUID unidadeId) {
        String sql =
                """
                select d.id as documento_id
                      ,d.protocolo
                      ,d.titulo
                      ,d.tipo
                      ,d.status
                from documentos d inner join unidades_tramitadoras ut on ut.id = d.unidade_atual_id
                where d.status = 'ARQUIVADO'
                and   ut.id = ?
                order by d.criado_em desc;
                """;
        return jdbcTemplate.query(sql, new DocumentoArquivadoRowMapper(), unidadeId);
    }
}
