package com.systemdoc.systemdocpoc.unidade.domain;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class UnidadeTramitadoraTest {

    @Test
    void deveCriarUnidadeAtivaPorPadrao() {
        UnidadeTramitadora unidade = new UnidadeTramitadora("GAB", "Gabinete");

        assertNotNull(unidade.getId());
        assertEquals("GAB", unidade.getSigla());
        assertEquals("Gabinete", unidade.getNome());
        assertTrue(unidade.isAtiva());
        assertNotNull(unidade.getCriadaEm());
    }

    @Test
    void deveReconstruirUnidadeComFactoryMethod() {
        UUID id = UUID.randomUUID();
        OffsetDateTime criadaEm = OffsetDateTime.parse("2026-03-07T10:00:00Z");

        UnidadeTramitadora unidade = UnidadeTramitadora.of(id, "SG", "Secretaria Geral", false, criadaEm);

        assertEquals(id, unidade.getId());
        assertEquals("SG", unidade.getSigla());
        assertEquals("Secretaria Geral", unidade.getNome());
        assertFalse(unidade.isAtiva());
        assertEquals(criadaEm, unidade.getCriadaEm());
    }
}
