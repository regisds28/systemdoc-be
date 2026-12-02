package com.systemdoc.systemdocpoc.documento.adapter.out.persistence;

import com.systemdoc.systemdocpoc.documento.domain.DocumentoStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter
@Entity
@Table(name = "documentos")
class DocumentoEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String protocolo;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false, length = 4000)
    private String conteudo;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private DocumentoStatus status;

    @Column(nullable = false)
    private OffsetDateTime criadoEm;

    @Column(nullable = false)
    private OffsetDateTime atualizadoEm;

    @Column(nullable = false)
    private UUID unidadeAtualId;

    protected DocumentoEntity() {
    }
}
