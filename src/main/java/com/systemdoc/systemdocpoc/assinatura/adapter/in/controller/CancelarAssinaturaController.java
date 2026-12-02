package com.systemdoc.systemdocpoc.assinatura.adapter.in.controller;

import com.systemdoc.systemdocpoc.assinatura.adapter.in.controller.dto.CancelarAssinaturaDocumentosRequest;
import com.systemdoc.systemdocpoc.assinatura.application.port.in.CancelarAssinaturaDocumentoPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cancelar-assinaturas")
@RequiredArgsConstructor
class CancelarAssinaturaController {

    private final CancelarAssinaturaDocumentoPort cancelarAssinaturaDocumentoPort;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancelarAssinatura(@Valid @RequestBody CancelarAssinaturaDocumentosRequest request) {
        cancelarAssinaturaDocumentoPort.cancelarAssinatura(request.documentoIds());
    }
}
