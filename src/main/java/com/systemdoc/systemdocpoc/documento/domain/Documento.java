package com.systemdoc.systemdocpoc.documento.domain;

import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoEdicaoNaoPermitidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoAssinaturaNaoPermitidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoCancelarAssinaturaNaoPermitidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoArquivamentoNaoPermitidoException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoUnidadeAtualObrigatoriaException;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter
public class Documento {
    private UUID id;
    private String protocolo;
    private String titulo;
    private String tipo;
    private String conteudo;
    private DocumentoStatus status;
    private UUID unidadeAtualId;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    public Documento(String protocolo, String titulo, String tipo, String conteudo, UUID unidadeAtualId) {
        OffsetDateTime agora = OffsetDateTime.now();

        this.id = UUID.randomUUID();
        this.protocolo = protocolo;
        this.titulo = titulo;
        this.tipo = tipo;
        this.conteudo = conteudo;

        this.unidadeAtualId = unidadeAtualId;
        this.status = DocumentoStatus.ATIVO;
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    public boolean isMinuta() {
        return status == DocumentoStatus.ATIVO;
    }

    public void editar(String titulo, String tipo, String conteudo) {
        if (status == DocumentoStatus.ASSINADO || status == DocumentoStatus.ARQUIVADO) {
            throw new DocumentoEdicaoNaoPermitidaException();
        }
        this.titulo = titulo;
        this.tipo = tipo;
        this.conteudo = conteudo;
        this.atualizadoEm = OffsetDateTime.now();
    }

    public void moverParaUnidade(UUID unidadeId) {
        if (unidadeId == null) {
            throw new DocumentoUnidadeAtualObrigatoriaException();
        }
        this.unidadeAtualId = unidadeId;
        this.atualizadoEm = OffsetDateTime.now();
    }

    public void marcarAssinado() {
        if (status == DocumentoStatus.ASSINADO || status == DocumentoStatus.ARQUIVADO) {
            throw new DocumentoAssinaturaNaoPermitidaException(status);
        }
        this.status = DocumentoStatus.ASSINADO;
        this.atualizadoEm = OffsetDateTime.now();
    }

    public void cancelarAssinatura() {
        if (status != DocumentoStatus.ASSINADO) {
            throw new DocumentoCancelarAssinaturaNaoPermitidaException(status);
        }
        this.status = DocumentoStatus.ATIVO;
        this.atualizadoEm = OffsetDateTime.now();
    }

    public void arquivar(boolean possuiTramitacaoPendente) {
        if (possuiTramitacaoPendente) {
            throw new DocumentoArquivamentoNaoPermitidoException();
        }
        this.status = DocumentoStatus.ARQUIVADO;
        this.atualizadoEm = OffsetDateTime.now();
    }
}
