package com.systemdoc.systemdocpoc.leitura.internal.arquivado;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

class DocumentoArquivadoRowMapper implements RowMapper<DocumentoArquivado> {

    @Override
    public DocumentoArquivado mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new DocumentoArquivado(
                rs.getObject("documento_id", UUID.class),
                rs.getString("protocolo"),
                rs.getString("titulo"),
                rs.getString("tipo"),
                rs.getString("status")
        );
    }
}
