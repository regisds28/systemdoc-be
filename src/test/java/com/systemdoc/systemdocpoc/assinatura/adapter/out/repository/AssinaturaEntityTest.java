package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("unit")
class AssinaturaEntityTest {

    @Test
    void devePermitirCriacaoViaConstrutorPadraoEAlteracaoDeEstado() {
        UUID id = UUID.randomUUID();
        UUID documentoId = UUID.randomUUID();
        OffsetDateTime assinadoEm = OffsetDateTime.parse("2026-03-07T10:00:00Z");
        AssinaturaEntity entity = new AssinaturaEntity();

        entity.setId(id);
        entity.setDocumentoId(documentoId);
        entity.setAssinadoEm(assinadoEm);

        assertEquals(id, entity.getId());
        assertEquals(documentoId, entity.getDocumentoId());
        assertEquals(assinadoEm, entity.getAssinadoEm());
    }
}
