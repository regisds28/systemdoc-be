package com.systemdoc.systemdocpoc.unidade.adapter.out.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface UnidadeTramitadoraJpaRepository extends JpaRepository<UnidadeTramitadoraEntity, UUID> {

    Page<UnidadeTramitadoraEntity> findByAtivaTrue(Pageable pageable);
}
