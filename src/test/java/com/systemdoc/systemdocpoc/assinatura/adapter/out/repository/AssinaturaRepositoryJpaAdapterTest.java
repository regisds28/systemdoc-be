package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class AssinaturaRepositoryJpaAdapterTest {

    @Mock
    private AssinaturaJpaRepository assinaturaJpaRepository;

    @InjectMocks
    private AssinaturaRepositoryJpaAdapter adapter;

    @Test
    void deveInserirAssinaturaUsandoOperacaoIdempotenteNoBanco() {
        Assinatura assinatura = new Assinatura(UUID.randomUUID());

        when(assinaturaJpaRepository.registrarSeAusente(
                assinatura.getId(),
                assinatura.getDocumentoId(),
                assinatura.getAssinadoEm()
        )).thenReturn(1);

        assertDoesNotThrow(() -> adapter.registrar(assinatura));

        verify(assinaturaJpaRepository).registrarSeAusente(
                assinatura.getId(),
                assinatura.getDocumentoId(),
                assinatura.getAssinadoEm()
        );
    }

    @Test
    void deveVerificarExistenciaPorDocumentoId() {
        UUID documentoId = UUID.randomUUID();

        when(assinaturaJpaRepository.existsByDocumentoId(documentoId)).thenReturn(true, false);

        assertTrue(adapter.verificarExistencia(documentoId));
        assertFalse(adapter.verificarExistencia(documentoId));

        verify(assinaturaJpaRepository, times(2)).existsByDocumentoId(documentoId);
    }

    @Test
    void deveRemoverAssinaturaPorDocumentoId() {
        UUID documentoId = UUID.randomUUID();

        assertDoesNotThrow(() -> adapter.remover(documentoId));

        verify(assinaturaJpaRepository).deleteByDocumentoId(documentoId);
    }
}
