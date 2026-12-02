package com.systemdoc.systemdocpoc.leitura.internal.areceber;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

class DocumentoAReceberRowMapper implements RowMapper<DocumentoAReceber> {

    @Override
    public DocumentoAReceber mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new DocumentoAReceber(
                rs.getObject("tramitacaoId", UUID.class),
                rs.getObject("documentoId", UUID.class),
                rs.getString("protocolo"),
                rs.getString("titulo"),
                rs.getString("tipo"),
                rs.getString("status")
        );
    }
}
