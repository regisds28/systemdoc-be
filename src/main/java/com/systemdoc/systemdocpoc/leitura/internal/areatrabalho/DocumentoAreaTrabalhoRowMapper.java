package com.systemdoc.systemdocpoc.leitura.internal.areatrabalho;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

class DocumentoAreaTrabalhoRowMapper implements RowMapper<DocumentoAreaTrabalho> {

    @Override
    public DocumentoAreaTrabalho mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new DocumentoAreaTrabalho(
                rs.getObject("documentoId", UUID.class),
                rs.getString("protocolo"),
                rs.getString("titulo"),
                rs.getString("tipo"),
                rs.getString("status")
        );
    }
}
