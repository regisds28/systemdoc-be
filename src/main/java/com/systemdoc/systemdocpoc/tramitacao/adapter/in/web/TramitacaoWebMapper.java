package com.systemdoc.systemdocpoc.tramitacao.adapter.in.web;

import com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto.RegistrarTramitacaoRequest;
import com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto.TramitacaoResponse;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import org.mapstruct.Mapper;

@Mapper
interface TramitacaoWebMapper {

    Tramitacao toDomain(RegistrarTramitacaoRequest request);

    TramitacaoResponse toResponse(Tramitacao tramitacao);
}
