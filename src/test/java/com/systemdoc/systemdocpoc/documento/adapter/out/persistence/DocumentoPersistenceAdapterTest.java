package com.systemdoc.systemdocpoc.documento.adapter.out.persistence;

import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.DocumentoStatus;
import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@Tag("integration")
class DocumentoPersistenceAdapterTest extends PostgresIntegrationTest {

    @Autowired
    private DocumentoRepositoryPort documentoRepository;

    @Autowired
    private DocumentoJpaRepository documentoJpaRepository;

    @Autowired
    private TramitacaoRepositoryPort tramitacaoRepository;

    @Autowired
    private UnidadeTramitadoraRepositoryPort unidadeRepository;

    @Test
    void naoDevePersistirArquivamentoQuandoDocumentoPossuirTramitacaoPendente() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();

        criarUnidade(unidadeOrigemId, "ORQ", "Origem QA");
        criarUnidade(unidadeDestinoId, "DSQ", "Destino QA");

        Documento documento = documentoRepository.registrar(new Documento(
                "DOC-ARQ-BLOQ",
                "Documento Bloqueado",
                "OFICIO",
                "Conteudo",
                unidadeOrigemId
        ));

        tramitacaoRepository.registrar(new Tramitacao(
                documento.getId(),
                unidadeOrigemId,
                unidadeDestinoId,
                "Servidor",
                "Encaminhamento"
        ));

        DocumentoEntity entity = documentoJpaRepository.findById(documento.getId()).orElseThrow();
        entity.setStatus(DocumentoStatus.ARQUIVADO);
        entity.setAtualizadoEm(OffsetDateTime.now());

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> documentoJpaRepository.saveAndFlush(entity)
        );

        assertTrue(exception.getMostSpecificCause()
                .getMessage()
                .contains("Documento com tramitação pendente não pode ser arquivado"));
    }

    private void criarUnidade(UUID id, String sigla, String nome) {
        unidadeRepository.save(UnidadeTramitadora.of(
                id,
                sigla,
                nome,
                true,
                OffsetDateTime.now()
        ));
    }
}
