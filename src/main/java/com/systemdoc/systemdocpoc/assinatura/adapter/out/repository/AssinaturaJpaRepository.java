package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.UUID;

interface AssinaturaJpaRepository extends JpaRepository<AssinaturaEntity, UUID> {

    boolean existsByDocumentoId(UUID documentoId);

    void deleteByDocumentoId(UUID documentoId);

    @Modifying
    @Query(value = """
            insert into assinaturas (id, documento_id, assinado_em)
            values (:id, :documentoId, :assinadoEm)
            on conflict (documento_id) do nothing
            """, nativeQuery = true)
    int registrarSeAusente(@Param("id") UUID id,
                           @Param("documentoId") UUID documentoId,
                           @Param("assinadoEm") OffsetDateTime assinadoEm);
}
