package com.systemdoc.systemdocpoc.unidade.adapter.out.repository;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import org.mapstruct.Mapper;

@Mapper
interface UnidadeTramitadoraPersistenceMapper {

    UnidadeTramitadoraEntity toEntity(UnidadeTramitadora unidadeTramitadora);

    UnidadeTramitadora toDomain(UnidadeTramitadoraEntity unidadeTramitadoraEntity);

}
