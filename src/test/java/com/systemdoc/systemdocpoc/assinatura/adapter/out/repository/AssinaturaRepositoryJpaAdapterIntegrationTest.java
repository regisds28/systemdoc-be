package com.systemdoc.systemdocpoc.assinatura.adapter.out.repository;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.support.PostgresIntegrationTest;
import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Tag("integration")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AssinaturaRepositoryJpaAdapterIntegrationTest extends PostgresIntegrationTest {

    @Autowired
    private AssinaturaRepositoryJpaAdapter adapter;

    @Autowired
    private DocumentoRepositoryPort documentoRepository;

    @Autowired
    private UnidadeTramitadoraRepositoryPort unidadeRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirAssinaturaUmaUnicaVezQuandoMesmoDocumentoForRegistradoDuasVezes() {
        UUID documentoId = criarDocumento("SIG-SEQ", "PROC-ASS-SEQ-" + UUID.randomUUID());

        adapter.registrar(new Assinatura(documentoId));
        adapter.registrar(new Assinatura(documentoId));

        assertEquals(1L, contarAssinaturas(documentoId));
    }

    @Test
    void devePermitirRegistrosConcorrentesSemDuplicarAssinatura() throws Exception {
        UUID documentoId = criarDocumento("SIG-CON", "PROC-ASS-CON-" + UUID.randomUUID());
        CountDownLatch iniciar = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<?> primeira = executor.submit(() -> registrarAposSinal(documentoId, iniciar));
            Future<?> segunda = executor.submit(() -> registrarAposSinal(documentoId, iniciar));

            iniciar.countDown();

            primeira.get();
            segunda.get();
        } finally {
            executor.shutdownNow();
        }

        assertEquals(1L, contarAssinaturas(documentoId));
    }

    private void registrarAposSinal(UUID documentoId, CountDownLatch iniciar) {
        aguardar(iniciar);
        adapter.registrar(new Assinatura(documentoId));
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
        return entityManager.createQuery(
                        "select count(a) from AssinaturaEntity a where a.documentoId = :documentoId",
                        Long.class
                )
                .setParameter("documentoId", documentoId)
                .getSingleResult();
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
