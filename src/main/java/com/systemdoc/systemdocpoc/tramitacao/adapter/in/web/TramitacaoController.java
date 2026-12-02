package com.systemdoc.systemdocpoc.tramitacao.adapter.in.web;

import com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto.RecusarTramitacaoRequest;
import com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto.RegistrarTramitacaoRequest;
import com.systemdoc.systemdocpoc.tramitacao.adapter.in.web.dto.TramitacaoResponse;
import com.systemdoc.systemdocpoc.tramitacao.application.port.in.ReceberTramitacaoPort;
import com.systemdoc.systemdocpoc.tramitacao.application.port.in.RecusarTramitacaoPort;
import com.systemdoc.systemdocpoc.tramitacao.application.port.in.RegistrarTramitacaoPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/tramitacoes")
@RequiredArgsConstructor
class TramitacaoController {

    private final RegistrarTramitacaoPort registrarTramitacaoPort;
    private final ReceberTramitacaoPort receberTramitacaoPort;
    private final RecusarTramitacaoPort recusarTramitacaoPort;
    private final TramitacaoWebMapper tramitacaoWebMapper;

    @PostMapping
    ResponseEntity<TramitacaoResponse> registrar(@Valid @RequestBody RegistrarTramitacaoRequest request,
                                                 UriComponentsBuilder uriBuilder) {

        var tramitacao = registrarTramitacaoPort.registrar(tramitacaoWebMapper.toDomain(request));
        var response = tramitacaoWebMapper.toResponse(tramitacao);

        return ResponseEntity.created(uriBuilder.path("/tramitacoes/{tramitacaoId}")
                        .buildAndExpand(response.id())
                        .toUri())
                .body(response);
    }

    @PatchMapping("/{tramitacaoId}/recebimentos")
    TramitacaoResponse receber(@PathVariable UUID tramitacaoId) {
        return tramitacaoWebMapper.toResponse(receberTramitacaoPort.receber(tramitacaoId));
    }

    @PatchMapping("/{tramitacaoId}/recusas")
    @ResponseStatus(HttpStatus.OK)
    TramitacaoResponse recusar(@PathVariable UUID tramitacaoId,
                               @Valid @RequestBody RecusarTramitacaoRequest request) {
        return tramitacaoWebMapper.toResponse(recusarTramitacaoPort.recusar(tramitacaoId, request.justificativaRecusa()));
    }
}
