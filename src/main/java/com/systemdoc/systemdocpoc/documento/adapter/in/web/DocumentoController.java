package com.systemdoc.systemdocpoc.documento.adapter.in.web;

import com.systemdoc.systemdocpoc.documento.adapter.in.web.dto.DocumentoResponse;
import com.systemdoc.systemdocpoc.documento.adapter.in.web.dto.EditarDocumentoRequest;
import com.systemdoc.systemdocpoc.documento.adapter.in.web.dto.ProtocoloDocumentoRequest;
import com.systemdoc.systemdocpoc.documento.application.port.in.ArquivarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.ConsultarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.EditarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.ProtocolarDocumentoPort;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/documentos")
@RequiredArgsConstructor
class DocumentoController {

    private final ProtocolarDocumentoPort protocolarDocumentoPort;
    private final EditarDocumentoPort editarDocumentoPort;
    private final ArquivarDocumentoPort arquivarDocumentoPort;
    private final BuscarDocumentoPort buscarDocumentoPort;
    private final ConsultarDocumentoPort consultarDocumentoPort;

    private final DocumentoWebMapper documentoWebMapper;

    @PostMapping
    ResponseEntity<DocumentoResponse> protocolar(
            @Valid @RequestBody ProtocoloDocumentoRequest request,
            UriComponentsBuilder uriBuilder) {

        var response = documentoWebMapper.toResponse(protocolarDocumentoPort.protocolar(request));

        return ResponseEntity.created(uriBuilder
                        .path("/documentos/{documentoId}")
                        .buildAndExpand(response.documentoId()).toUri())
                .body(response);
    }

    @GetMapping("/{documentoId}")
    DocumentoResponse buscarPorId(@PathVariable UUID documentoId) {
        return documentoWebMapper.toResponse(buscarDocumentoPort.buscar(documentoId));
    }

    @PatchMapping("/{documentoId}")
    DocumentoResponse editar(@PathVariable UUID documentoId, @Valid @RequestBody EditarDocumentoRequest editarDocumento) {
        return documentoWebMapper.toResponse(
                editarDocumentoPort.editar(
                        documentoId,
                        editarDocumento.titulo(),
                        editarDocumento.tipo(),
                        editarDocumento.conteudo()
                )
        );
    }

    @PatchMapping("/{documentoId}/arquivar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void arquivar(@PathVariable UUID documentoId) {
        arquivarDocumentoPort.arquivar(documentoId);
    }

    @GetMapping("/unidades/{unidadeId}/ativos")
    List<DocumentoAreaTrabalho> buscarDocumentosAtivosPorUnidade(@PathVariable UUID unidadeId) {
        return consultarDocumentoPort.consultarDocumentosAtivosPorUnidade(unidadeId);
    }

    @GetMapping("/unidades/{unidadeId}/arquivados")
    List<DocumentoArquivado> buscarDocumentosArquivadosPorUnidade(@PathVariable UUID unidadeId) {
        return consultarDocumentoPort.consultarDocumentosArquivadosPorUnidade(unidadeId);
    }

    @GetMapping("/unidades/{unidadeId}/pendentes-recebimento")
    List<DocumentoAReceber> buscarDocumentosPendentesRecebimentoPorUnidade(@PathVariable UUID unidadeId) {
        return consultarDocumentoPort.consultarDocumentosPendentesRecebimentoPorUnidade(unidadeId);
    }

    @GetMapping("/unidades/{unidadeId}/enviados")
    List<DocumentoEnviado> buscarDocumentosEnviadosPorUnidade(@PathVariable UUID unidadeId) {
        return consultarDocumentoPort.consultarDocumentosEnviadosPorUnidade(unidadeId);
    }
}
