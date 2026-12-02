package com.systemdoc.systemdocpoc.tramitacao.domain;

import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoInvalidaException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("unit")
class TramitacaoTest {

    @Test
    void deveCriarTramitacaoPendente() {
        Tramitacao tramitacao = new Tramitacao(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Servidor",
                "Despacho"
        );

        assertNotNull(tramitacao.getId());
        assertEquals(StatusTramitacao.PENDENTE_RECEBIMENTO, tramitacao.getStatusRecebimento());
        assertNotNull(tramitacao.getTramitadoEm());
    }

    @Test
    void deveReceberTramitacaoPendente() {
        Tramitacao tramitacao = novaTramitacao();

        tramitacao.receber();

        assertEquals(StatusTramitacao.RECEBIDA, tramitacao.getStatusRecebimento());
        assertNotNull(tramitacao.getRecebidoEm());
        assertNull(tramitacao.getRecusadoEm());
        assertNull(tramitacao.getJustificativaRecusa());
    }

    @Test
    void deveRecusarTramitacaoPendenteComJustificativaTratada() {
        Tramitacao tramitacao = novaTramitacao();

        tramitacao.recusar("  unidade indisponivel  ");

        assertEquals(StatusTramitacao.RECUSADA, tramitacao.getStatusRecebimento());
        assertEquals("unidade indisponivel", tramitacao.getJustificativaRecusa());
        assertNotNull(tramitacao.getRecusadoEm());
        assertNull(tramitacao.getRecebidoEm());
    }

    @Test
    void naoDeveReceberOuRecusarQuandoNaoEstiverPendente() {
        Tramitacao tramitacao = novaTramitacao();
        tramitacao.receber();

        assertThrows(TramitacaoInvalidaException.class, tramitacao::receber);
        assertThrows(TramitacaoInvalidaException.class, () -> tramitacao.recusar("motivo"));
    }

    @Test
    void naoDeveRecusarSemJustificativa() {
        Tramitacao tramitacao = novaTramitacao();

        assertThrows(TramitacaoInvalidaException.class, () -> tramitacao.recusar(" "));
    }

    @Test
    void naoDeveCriarTramitacaoSemDespacho() {
        assertThrows(TramitacaoInvalidaException.class, () -> new Tramitacao(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Servidor",
                " "
        ));
    }

    @Test
    void naoDeveCriarTramitacaoSemDespachante() {
        assertThrows(TramitacaoInvalidaException.class, () -> new Tramitacao(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                " ",
                "Despacho"
        ));
    }

    private static Tramitacao novaTramitacao() {
        return new Tramitacao(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Servidor",
                "Despacho"
        );
    }
}
