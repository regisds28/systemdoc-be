package com.systemdoc.systemdocpoc.tramitacao.domain;

import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoInvalidaException;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter
public class Tramitacao {

    private UUID id;
    private UUID documentoId;
    private UUID unidadeOrigemId;
    private UUID unidadeDestinoId;
    private String despachante;
    private String despacho;
    private StatusTramitacao statusRecebimento;
    private OffsetDateTime tramitadoEm;
    private OffsetDateTime recebidoEm;
    private OffsetDateTime recusadoEm;
    private String justificativaRecusa;

    public Tramitacao(UUID documentoId, UUID unidadeOrigemId, UUID unidadeDestinoId, String despachante, String despacho) {
        if (despachante == null || despachante.isBlank()) {
            throw new TramitacaoInvalidaException("Despachante é obrigatório.");
        }
        if (despacho == null || despacho.isBlank()) {
            throw new TramitacaoInvalidaException("Despacho é obrigatório.");
        }
        this.id = UUID.randomUUID();
        this.documentoId = documentoId;
        this.unidadeOrigemId = unidadeOrigemId;
        this.unidadeDestinoId = unidadeDestinoId;
        this.despachante = despachante.trim();
        this.despacho = despacho.trim();
        this.statusRecebimento = StatusTramitacao.PENDENTE_RECEBIMENTO;
        this.tramitadoEm = OffsetDateTime.now();
    }

    public void receber() {
        if (statusRecebimento != StatusTramitacao.PENDENTE_RECEBIMENTO) {
            throw new TramitacaoInvalidaException("Somente tramitações pendentes podem ser recebidas.");
        }
        this.statusRecebimento = StatusTramitacao.RECEBIDA;
        this.recebidoEm = OffsetDateTime.now();
        this.recusadoEm = null;
        this.justificativaRecusa = null;
    }

    public void recusar(String justificativa) {
        if (statusRecebimento != StatusTramitacao.PENDENTE_RECEBIMENTO) {
            throw new TramitacaoInvalidaException("Somente tramitações pendentes podem ser recusadas.");
        }
        if (justificativa == null || justificativa.isBlank()) {
            throw new TramitacaoInvalidaException("Justificativa de recusa é obrigatória.");
        }
        this.statusRecebimento = StatusTramitacao.RECUSADA;
        this.recusadoEm = OffsetDateTime.now();
        this.recebidoEm = null;
        this.justificativaRecusa = justificativa.trim();
    }
}
