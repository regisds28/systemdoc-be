package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("unit")
class AssinaturaPersistenceMapperTest {

    private final AssinaturaPersistenceMapper mapper =
            Mappers.getMapper(AssinaturaPersistenceMapper.class);

    @Test
    void deveMapearAssinaturaParaEntity() {
        UUID id = UUID.randomUUID();
        UUID documentoId = UUID.randomUUID();
        OffsetDateTime assinadoEm = OffsetDateTime.parse("2026-03-07T10:00:00Z");
        Assinatura assinatura = Assinatura.of(id, documentoId, assinadoEm);

        AssinaturaEntity entity = mapper.toEntity(assinatura);

        assertEquals(id, entity.getId());
        assertEquals(documentoId, entity.getDocumentoId());
        assertEquals(assinadoEm, entity.getAssinadoEm());
    }

    @Test
    void deveMapearEntityParaAssinatura() {
        UUID id = UUID.randomUUID();
        UUID documentoId = UUID.randomUUID();
        OffsetDateTime assinadoEm = OffsetDateTime.parse("2026-03-07T10:00:00Z");

        AssinaturaEntity entity = new AssinaturaEntity();
        entity.setId(id);
        entity.setDocumentoId(documentoId);
        entity.setAssinadoEm(assinadoEm);

        Assinatura assinatura = mapper.toDomain(entity);

        assertEquals(id, assinatura.getId());
        assertEquals(documentoId, assinatura.getDocumentoId());
        assertEquals(assinadoEm, assinatura.getAssinadoEm());
    }
}
