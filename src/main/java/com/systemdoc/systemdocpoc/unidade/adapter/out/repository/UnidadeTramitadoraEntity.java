package com.systemdoc.systemdocpoc.unidade.adapter.out.repository;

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
@Table(name = "unidades_tramitadoras")
class UnidadeTramitadoraEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String sigla;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private boolean ativa;

    @Column(nullable = false)
    private OffsetDateTime criadaEm;

    protected UnidadeTramitadoraEntity() {
    }
}
