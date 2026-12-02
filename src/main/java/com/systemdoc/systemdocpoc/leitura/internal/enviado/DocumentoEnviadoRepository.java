package com.systemdoc.systemdocpoc.leitura.internal.enviado;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class DocumentoEnviadoRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<DocumentoEnviado> buscarPorUnidadeOrigem(UUID unidadeOrigemId) {
        String sql =
                """
                select t.documento_id
                      ,d.protocolo
                      ,d.titulo
                      ,d.tipo
                      ,ut.sigla || ' - ' || ut.nome as unidade_tramitadora
                      ,t.tramitado_em
                      ,t.status_recebimento as status
                from tramitacoes t inner join documentos d on t.documento_id = d.id
                                   inner join unidades_tramitadoras ut on ut.id = t.unidade_destino_id
                where t.unidade_origem_id = ?
                order by t.tramitado_em desc
                """;
        return jdbcTemplate.query(sql, new DocumentoEnviadoRowMapper(), unidadeOrigemId);
    }
}
