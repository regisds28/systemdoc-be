package com.systemdoc.systemdocpoc.unidade.adapter.out.repository;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.exception.UnidadeSiglaDuplicadaException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class UnidadeTramitadoraRepositoryJpaAdapterTest {

    @Mock
    private UnidadeTramitadoraJpaRepository repository;

    @Mock
    private UnidadeTramitadoraPersistenceMapper mapper;

    @InjectMocks
    private UnidadeTramitadoraRepositoryJpaAdapter adapter;

    @Test
    void deveTraduzirViolacaoDeUnicidadeDeSigla() {
        UnidadeTramitadora unidade = new UnidadeTramitadora("GAB", "Gabinete");
        UnidadeTramitadoraEntity entity = new UnidadeTramitadoraEntity();

        when(mapper.toEntity(unidade)).thenReturn(entity);
        when(repository.saveAndFlush(entity))
                .thenThrow(new DataIntegrityViolationException("violou uk_unidades_tramitadoras_sigla"));

        UnidadeSiglaDuplicadaException exception = assertThrows(
                UnidadeSiglaDuplicadaException.class,
                () -> adapter.save(unidade)
        );

        assertEquals("Já existe unidade com sigla: GAB", exception.getMessage());
        verify(mapper).toEntity(unidade);
        verify(repository).saveAndFlush(entity);
    }
}
