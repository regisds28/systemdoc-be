package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter
@Entity
@Table(name = "assinaturas")
class AssinaturaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID documentoId;

    @Column(nullable = false)
    private OffsetDateTime assinadoEm;

    protected AssinaturaEntity() {
    }
}
