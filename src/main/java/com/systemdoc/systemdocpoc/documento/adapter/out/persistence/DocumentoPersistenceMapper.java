package com.systemdoc.systemdocpoc.documento.adapter.out.persistence;

import com.systemdoc.systemdocpoc.documento.domain.Documento;
import org.mapstruct.Mapper;

@Mapper
interface DocumentoPersistenceMapper {

    DocumentoEntity toEntity(Documento documento);

    Documento toDomain(DocumentoEntity entity);
}
