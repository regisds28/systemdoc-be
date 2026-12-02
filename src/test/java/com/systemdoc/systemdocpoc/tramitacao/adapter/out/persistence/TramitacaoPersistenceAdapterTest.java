package com.systemdoc.systemdocpoc.tramitacao.adapter.out.persistence;

import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoInvalidaException;
import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@Tag("integration")
class TramitacaoPersistenceAdapterTest extends PostgresIntegrationTest {

    @Autowired
    private TramitacaoPersistenceAdapter adapter;

    @Autowired
    private DocumentoRepositoryPort documentoRepository;

    @Autowired
    private UnidadeTramitadoraRepositoryPort unidadeRepository;

    @Test
    void devePersistirEBuscarTramitacaoPorId() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();

        criarUnidade(unidadeOrigemId, "ORI", "Unidade de Origem");
        criarUnidade(unidadeDestinoId, "DST", "Unidade de Destino");

        Documento documento = documentoRepository.registrar(new Documento(
                "DOC-A",
                "Documento A",
                "OFICIO",
                "Conteudo A",
                unidadeOrigemId
        ));

        Tramitacao tramitacao = adapter.registrar(new Tramitacao(
                documento.getId(),
                unidadeOrigemId,
                unidadeDestinoId,
                "Servidor A",
                "Despacho A"
        ));

        Optional<Tramitacao> encontrada = adapter.buscarPorId(tramitacao.getId());

        assertTrue(encontrada.isPresent());
        assertEquals(tramitacao.getId(), encontrada.get().getId());
        assertEquals(documento.getId(), encontrada.get().getDocumentoId());
    }

    @Test
    void deveVerificarSeExisteTramitacaoPendenteParaODocumento() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();

        criarUnidade(unidadeOrigemId, "ORP", "Unidade de Origem Pendente");
        criarUnidade(unidadeDestinoId, "DSP", "Unidade de Destino Pendente");

        Documento documento = documentoRepository.registrar(new Documento(
                "DOC-PENDENTE",
                "Documento Pendente",
                "OFICIO",
                "Conteudo Pendente",
                unidadeOrigemId
        ));

        adapter.registrar(new Tramitacao(
                documento.getId(),
                unidadeOrigemId,
                unidadeDestinoId,
                "Servidor",
                "Despacho"
        ));

        assertTrue(adapter.verificarTramitacaoPendenteDeAceite(documento.getId()));
        assertFalse(adapter.verificarTramitacaoPendenteDeAceite(UUID.randomUUID()));
    }

    @Test
    void deveBuscarTramitacoesPorUnidadeOrigem() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoId = UUID.randomUUID();

        criarUnidade(unidadeOrigemId, "ORL", "Unidade de Origem Listagem");
        criarUnidade(unidadeDestinoId, "DSL", "Unidade de Destino Listagem");

        Documento documentoA = documentoRepository.registrar(new Documento(
                "DOC-LISTA-A",
                "Documento Lista A",
                "OFICIO",
                "Conteudo Lista A",
                unidadeOrigemId
        ));
        Documento documentoB = documentoRepository.registrar(new Documento(
                "DOC-LISTA-B",
                "Documento Lista B",
                "OFICIO",
                "Conteudo Lista B",
                unidadeOrigemId
        ));

        Tramitacao primeira = adapter.registrar(new Tramitacao(
                documentoA.getId(),
                unidadeOrigemId,
                unidadeDestinoId,
                "Servidor A",
                "Despacho A"
        ));
        Tramitacao segunda = adapter.registrar(new Tramitacao(
                documentoB.getId(),
                unidadeOrigemId,
                unidadeDestinoId,
                "Servidor B",
                "Despacho B"
        ));

        List<Tramitacao> tramitacoes = adapter.buscarTramitacoesPorUnidadeId(unidadeOrigemId);

        assertEquals(2, tramitacoes.size());
        assertEquals(List.of(primeira.getId(), segunda.getId()),
                tramitacoes.stream().map(Tramitacao::getId).toList());
    }

    @Test
    void naoDevePermitirDuasTramitacoesPendentesParaOMesmoDocumento() {
        UUID unidadeOrigemId = UUID.randomUUID();
        UUID unidadeDestinoAId = UUID.randomUUID();
        UUID unidadeDestinoBId = UUID.randomUUID();

        criarUnidade(unidadeOrigemId, "OR2", "Unidade de Origem 2");
        criarUnidade(unidadeDestinoAId, "D2A", "Unidade de Destino 2A");
        criarUnidade(unidadeDestinoBId, "D2B", "Unidade de Destino 2B");

        Documento documento = documentoRepository.registrar(new Documento(
                "DOC-UNICO-PENDENTE",
                "Documento Unico",
                "OFICIO",
                "Conteudo Unico",
                unidadeOrigemId
        ));

        adapter.registrar(new Tramitacao(
                documento.getId(),
                unidadeOrigemId,
                unidadeDestinoAId,
                "Servidor A",
                "Despacho A"
        ));

        TramitacaoInvalidaException exception = assertThrows(TramitacaoInvalidaException.class, () -> {
            adapter.registrar(new Tramitacao(
                    documento.getId(),
                    unidadeOrigemId,
                    unidadeDestinoBId,
                    "Servidor B",
                    "Despacho B"
            ));
        });

        assertEquals("Documento já possui tramitação pendente.", exception.getMessage());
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
