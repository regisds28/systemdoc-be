package com.systemdoc.systemdocpoc.tramitacao.adapter.out.persistence;

import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import org.mapstruct.Mapper;

@Mapper
interface TramitacaoPersistenceMapper {

    TramitacaoEntity toEntity(Tramitacao tramitacao);

    Tramitacao toDomain(TramitacaoEntity tramitacaoEntity);
}
