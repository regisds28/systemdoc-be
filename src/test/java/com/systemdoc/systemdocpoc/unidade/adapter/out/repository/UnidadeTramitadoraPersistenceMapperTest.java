package com.systemdoc.systemdocpoc.unidade.adapter.out.repository;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class UnidadeTramitadoraPersistenceMapperTest {

    private final UnidadeTramitadoraPersistenceMapper mapper =
            Mappers.getMapper(UnidadeTramitadoraPersistenceMapper.class);

    @Test
    void deveMapearUnidadeParaEntity() {
        UUID id = UUID.randomUUID();
        OffsetDateTime criadaEm = OffsetDateTime.parse("2026-03-07T10:00:00Z");
        UnidadeTramitadora unidade = UnidadeTramitadora.of(id, "GAB", "Gabinete", true, criadaEm);

        UnidadeTramitadoraEntity entity = mapper.toEntity(unidade);

        assertEquals(id, entity.getId());
        assertEquals("GAB", entity.getSigla());
        assertEquals("Gabinete", entity.getNome());
        assertTrue(entity.isAtiva());
        assertEquals(criadaEm, entity.getCriadaEm());
    }

    @Test
    void deveMapearEntityParaUnidade() {
        UUID id = UUID.randomUUID();
        OffsetDateTime criadaEm = OffsetDateTime.parse("2026-03-07T10:00:00Z");
        UnidadeTramitadoraEntity entity = new UnidadeTramitadoraEntity();
        entity.setId(id);
        entity.setSigla("SG");
        entity.setNome("Secretaria Geral");
        entity.setAtiva(false);
        entity.setCriadaEm(criadaEm);

        UnidadeTramitadora unidade = mapper.toDomain(entity);

        assertEquals(id, unidade.getId());
        assertEquals("SG", unidade.getSigla());
        assertEquals("Secretaria Geral", unidade.getNome());
        assertFalse(unidade.isAtiva());
        assertEquals(criadaEm, unidade.getCriadaEm());
    }
}
