package com.systemdoc.systemdocpoc.documento.adapter.out.persistence;

import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoProtocoloDuplicadoException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class DocumentoPersistenceAdapterUnitTest {

    @Mock
    private DocumentoJpaRepository documentoJpaRepository;

    @Mock
    private DocumentoPersistenceMapper documentoPersistenceMapper;

    @InjectMocks
    private DocumentoPersistenceAdapter adapter;

    @Test
    void deveTraduzirViolacaoDeUnicidadeDeProtocolo() {
        Documento documento = new Documento("PROC-001", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        DocumentoEntity entity = new DocumentoEntity();

        when(documentoPersistenceMapper.toEntity(documento)).thenReturn(entity);
        when(documentoJpaRepository.saveAndFlush(entity))
                .thenThrow(new DataIntegrityViolationException("violou uk_documentos_protocolo"));

        DocumentoProtocoloDuplicadoException exception = assertThrows(
                DocumentoProtocoloDuplicadoException.class,
                () -> adapter.registrar(documento)
        );

        assertEquals("Já existe documento com protocolo: PROC-001", exception.getMessage());
        verify(documentoPersistenceMapper).toEntity(documento);
        verify(documentoJpaRepository).saveAndFlush(entity);
    }
}
