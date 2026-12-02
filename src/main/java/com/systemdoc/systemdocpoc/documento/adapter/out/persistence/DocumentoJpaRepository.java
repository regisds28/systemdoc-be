package com.systemdoc.systemdocpoc.documento.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface DocumentoJpaRepository extends JpaRepository<DocumentoEntity, UUID> {

}
