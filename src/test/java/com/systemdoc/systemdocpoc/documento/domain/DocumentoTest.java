package com.systemdoc.systemdocpoc.documento.domain;

import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoEdicaoNaoPermitidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoAssinaturaNaoPermitidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoCancelarAssinaturaNaoPermitidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoArquivamentoNaoPermitidoException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoUnidadeAtualObrigatoriaException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("unit")
class DocumentoTest {

    @Test
    void deveCriarDocumentoComoAtivoEMinuta() {
        UUID unidadeId = UUID.randomUUID();

        Documento documento = new Documento("PROC-1", "Titulo", "OFICIO", "Conteudo", unidadeId);

        assertNotNull(documento.getId());
        assertEquals("PROC-1", documento.getProtocolo());
        assertEquals("Titulo", documento.getTitulo());
        assertEquals("OFICIO", documento.getTipo());
        assertEquals("Conteudo", documento.getConteudo());
        assertEquals(DocumentoStatus.ATIVO, documento.getStatus());
        assertEquals(unidadeId, documento.getUnidadeAtualId());
        assertNotNull(documento.getCriadoEm());
        assertNotNull(documento.getAtualizadoEm());
        assertTrue(documento.isMinuta());
    }

    @Test
    void deveEditarDocumentoAtivoEAtualizarData() {
        Documento documento = new Documento("PROC-2", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        OffsetDateTime atualizadoEmAntes = documento.getAtualizadoEm();

        documento.editar("Novo titulo", "MEMO", "Novo conteudo");

        assertEquals("Novo titulo", documento.getTitulo());
        assertEquals("MEMO", documento.getTipo());
        assertEquals("Novo conteudo", documento.getConteudo());
        assertTrue(documento.getAtualizadoEm().isAfter(atualizadoEmAntes)
                || documento.getAtualizadoEm().isEqual(atualizadoEmAntes));
    }

    @Test
    void naoDeveEditarDocumentoAssinadoOuArquivado() {
        Documento assinado = new Documento("PROC-3", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        assinado.marcarAssinado();

        Documento arquivado = new Documento("PROC-4", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        arquivado.arquivar(false);

        assertThrows(DocumentoEdicaoNaoPermitidaException.class,
                () -> assinado.editar("Novo", "MEMO", "Conteudo"));
        assertThrows(DocumentoEdicaoNaoPermitidaException.class,
                () -> arquivado.editar("Novo", "MEMO", "Conteudo"));
    }

    @Test
    void deveMoverMarcarAssinadoEArquivarDocumento() {
        Documento documento = new Documento("PROC-5", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        UUID novaUnidadeId = UUID.randomUUID();

        documento.moverParaUnidade(novaUnidadeId);
        documento.marcarAssinado();
        documento.arquivar(false);

        assertEquals(novaUnidadeId, documento.getUnidadeAtualId());
        assertEquals(DocumentoStatus.ARQUIVADO, documento.getStatus());
    }

    @Test
    void naoDeveMarcarAssinadoDocumentoJaAssinadoOuArquivado() {
        Documento assinado = new Documento("PROC-6", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        assinado.marcarAssinado();

        Documento arquivado = new Documento("PROC-7", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        arquivado.arquivar(false);

        assertThrows(DocumentoAssinaturaNaoPermitidaException.class, assinado::marcarAssinado);
        assertThrows(DocumentoAssinaturaNaoPermitidaException.class, arquivado::marcarAssinado);
    }

    @Test
    void deveCancelarAssinaturaDeDocumentoAssinadoVoltandoParaAtivo() {
        Documento documento = new Documento("PROC-10", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        documento.marcarAssinado();
        OffsetDateTime atualizadoEmAntes = documento.getAtualizadoEm();

        documento.cancelarAssinatura();

        assertEquals(DocumentoStatus.ATIVO, documento.getStatus());
        assertTrue(documento.getAtualizadoEm().isAfter(atualizadoEmAntes)
                || documento.getAtualizadoEm().isEqual(atualizadoEmAntes));
    }

    @Test
    void naoDeveCancelarAssinaturaDeDocumentoQueNaoEstiverAssinado() {
        Documento ativo = new Documento("PROC-11", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        Documento arquivado = new Documento("PROC-12", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());
        arquivado.arquivar(false);

        assertThrows(DocumentoCancelarAssinaturaNaoPermitidaException.class, ativo::cancelarAssinatura);
        assertThrows(DocumentoCancelarAssinaturaNaoPermitidaException.class, arquivado::cancelarAssinatura);
    }

    @Test
    void naoDeveMoverDocumentoSemUnidade() {
        Documento documento = new Documento("PROC-8", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        assertThrows(DocumentoUnidadeAtualObrigatoriaException.class, () -> documento.moverParaUnidade(null));
    }

    @Test
    void naoDeveArquivarDocumentoComTramitacaoPendente() {
        Documento documento = new Documento("PROC-9", "Titulo", "OFICIO", "Conteudo", UUID.randomUUID());

        assertThrows(DocumentoArquivamentoNaoPermitidoException.class, () -> documento.arquivar(true));
        assertEquals(DocumentoStatus.ATIVO, documento.getStatus());
    }
}
