package com.systemdoc.systemdocpoc.documento.adapter.in.web;

import com.systemdoc.systemdocpoc.documento.adapter.in.web.dto.DocumentoResponse;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface DocumentoWebMapper {

    @Mapping(target = "documentoId", source = "id")
    DocumentoResponse toResponse(Documento documento);
}
