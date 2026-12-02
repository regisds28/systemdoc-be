package com.systemdoc.systemdocpoc.assinatura.domain;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Tag("unit")
class AssinaturaTest {

    @Test
    void deveCriarAssinaturaComIdentificadorEData() {
        UUID documentoId = UUID.randomUUID();

        Assinatura assinatura = new Assinatura(documentoId);

        assertNotNull(assinatura.getId());
        assertEquals(documentoId, assinatura.getDocumentoId());
        assertNotNull(assinatura.getAssinadoEm());
    }

    @Test
    void deveReconstruirAssinaturaComFactoryMethod() {
        UUID id = UUID.randomUUID();
        UUID documentoId = UUID.randomUUID();
        OffsetDateTime assinadoEm = OffsetDateTime.parse("2026-03-07T10:00:00Z");

        Assinatura assinatura = Assinatura.of(id, documentoId, assinadoEm);

        assertEquals(id, assinatura.getId());
        assertEquals(documentoId, assinatura.getDocumentoId());
        assertEquals(assinadoEm, assinatura.getAssinadoEm());
    }
}
