package com.systemdoc.systemdocpoc.unidade.application.core.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter
public class UnidadeTramitadora {

    private UUID id;
    private String sigla;
    private String nome;
    private boolean ativa;
    private OffsetDateTime criadaEm;

    public UnidadeTramitadora(String sigla, String nome) {
        this.id = UUID.randomUUID();
        this.sigla = sigla;
        this.nome = nome;
        this.ativa = true;
        this.criadaEm = OffsetDateTime.now();
    }

    private UnidadeTramitadora(UUID id, String sigla, String nome, boolean ativa, OffsetDateTime criadaEm) {
        this.id = id;
        this.sigla = sigla;
        this.nome = nome;
        this.ativa = ativa;
        this.criadaEm = criadaEm;
    }

    public static UnidadeTramitadora of(UUID id, String sigla, String nome, boolean ativa, OffsetDateTime criadaEm) {
        return new UnidadeTramitadora(id, sigla, nome, ativa, criadaEm);
    }
}
