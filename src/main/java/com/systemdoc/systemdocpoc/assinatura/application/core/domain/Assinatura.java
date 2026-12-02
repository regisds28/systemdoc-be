package com.systemdoc.systemdocpoc.assinatura.application.core.domain;

import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
public class Assinatura {

    private final UUID id;
    private final UUID documentoId;
    private final OffsetDateTime assinadoEm;

    public Assinatura(UUID documentoId) {
        this(UUID.randomUUID(), documentoId, OffsetDateTime.now());
    }

    private Assinatura(UUID id, UUID documentoId, OffsetDateTime assinadoEm) {
        this.id = id;
        this.documentoId = documentoId;
        this.assinadoEm = assinadoEm;
    }

    public static Assinatura of(UUID id, UUID documentoId, OffsetDateTime assinadoEm) {
        return new Assinatura(id, documentoId, assinadoEm);
    }
}
