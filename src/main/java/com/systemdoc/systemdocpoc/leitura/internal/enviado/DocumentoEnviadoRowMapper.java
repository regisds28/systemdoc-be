package com.systemdoc.systemdocpoc.leitura.internal.enviado;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

class DocumentoEnviadoRowMapper implements RowMapper<DocumentoEnviado> {

    @Override
    public DocumentoEnviado mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new DocumentoEnviado(
                rs.getObject("documento_id", UUID.class),
                rs.getString("protocolo"),
                rs.getString("titulo"),
                rs.getString("tipo"),
                rs.getString("unidade_tramitadora"),
                rs.getObject("tramitado_em", OffsetDateTime.class),
                rs.getString("status")
        );
    }
}
