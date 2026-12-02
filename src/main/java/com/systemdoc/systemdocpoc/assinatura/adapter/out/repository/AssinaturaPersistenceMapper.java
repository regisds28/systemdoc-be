package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import org.mapstruct.Mapper;

@Mapper
interface AssinaturaPersistenceMapper {

    AssinaturaEntity toEntity(Assinatura assinatura);

    default Assinatura toDomain(AssinaturaEntity assinaturaEntity) {
        if (assinaturaEntity == null) {
            return null;
        }

        return Assinatura.of(
                assinaturaEntity.getId(),
                assinaturaEntity.getDocumentoId(),
                assinaturaEntity.getAssinadoEm()
        );
    }
}
