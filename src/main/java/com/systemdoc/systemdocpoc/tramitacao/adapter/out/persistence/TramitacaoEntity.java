package com.systemdoc.systemdocpoc.tramitacao.adapter.out.persistence;

import com.systemdoc.systemdocpoc.tramitacao.domain.StatusTramitacao;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter
@Entity
@Table(name = "tramitacoes")
class TramitacaoEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID documentoId;

    @Column(nullable = false)
    private UUID unidadeOrigemId;

    @Column(nullable = false)
    private UUID unidadeDestinoId;

    @Column(nullable = false)
    private String despachante;

    @Column(nullable = false, length = 2000)
    private String despacho;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTramitacao statusRecebimento;

    @Column(nullable = false)
    private OffsetDateTime tramitadoEm;

    private OffsetDateTime recebidoEm;

    private OffsetDateTime recusadoEm;

    @Column(length = 2000)
    private String justificativaRecusa;

    protected TramitacaoEntity() {
    }
}
