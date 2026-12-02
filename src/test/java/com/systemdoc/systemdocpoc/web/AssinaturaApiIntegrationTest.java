package com.systemdoc.systemdocpoc.web;

import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.DocumentoStatus;
import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("integration")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AssinaturaApiIntegrationTest extends PostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DocumentoRepositoryPort documentoRepository;

    @Autowired
    private UnidadeTramitadoraRepositoryPort unidadeRepository;

    @Autowired
    private BuscarDocumentoPort buscarDocumentoPort;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveTratarChamadasConcorrentesAoEndpointDeAssinaturaComoIdempotentes() throws Exception {
        UUID documentoId = criarDocumento("API", "PROC-ASS-API-" + UUID.randomUUID());
        String payload = """
                {
                  "documentoIds": ["%s"]
                }
                """.formatted(documentoId);
        CountDownLatch iniciar = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        List<Integer> statusCodes;
        try {
            Future<Integer> primeira = executor.submit(() -> assinarAposSinal(payload, iniciar));
            Future<Integer> segunda = executor.submit(() -> assinarAposSinal(payload, iniciar));

            iniciar.countDown();

            statusCodes = List.of(primeira.get(), segunda.get());
        } finally {
            executor.shutdownNow();
        }

        assertEquals(List.of(204, 204), statusCodes.stream().sorted().toList());
        assertEquals(1L, contarAssinaturas(documentoId));
        assertEquals(DocumentoStatus.ASSINADO, buscarDocumentoPort.buscar(documentoId).getStatus());
    }

    private int assinarAposSinal(String payload, CountDownLatch iniciar) {
        aguardar(iniciar);
        try {
            return mockMvc.perform(post("/assinaturas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andReturn()
                    .getResponse()
                    .getStatus();
        } catch (Exception exception) {
            throw new IllegalStateException("Falha ao executar requisicao concorrente de assinatura", exception);
        }
    }

    private UUID criarDocumento(String sigla, String protocolo) {
        UUID unidadeId = UUID.randomUUID();
        unidadeRepository.save(UnidadeTramitadora.of(
                unidadeId,
                sigla,
                "Unidade " + sigla,
                true,
                OffsetDateTime.now()
        ));

        Documento documento = documentoRepository.registrar(new Documento(
                protocolo,
                "Documento de assinatura",
                "OFICIO",
                "Conteudo",
                unidadeId
        ));
        return documento.getId();
    }

    private long contarAssinaturas(UUID documentoId) {
        entityManager.clear();
        return ((Number) entityManager.createNativeQuery(
                        "select count(*) from assinaturas where documento_id = :documentoId"
                )
                .setParameter("documentoId", documentoId)
                .getSingleResult()).longValue();
    }

    private void aguardar(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Thread interrompida durante sincronizacao do teste", exception);
        }
    }
}
