package com.systemdoc.systemdocpoc.unidade.adapter.in.controller.dto;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UnidadeResponse(UUID id, String sigla, String nome, boolean ativa, OffsetDateTime criadaEm) {

    public static UnidadeResponse from(UnidadeTramitadora unidade) {
        return new UnidadeResponse(
                unidade.getId(),
                unidade.getSigla(),
                unidade.getNome(),
                unidade.isAtiva(),
                unidade.getCriadaEm()
        );
    }
}
