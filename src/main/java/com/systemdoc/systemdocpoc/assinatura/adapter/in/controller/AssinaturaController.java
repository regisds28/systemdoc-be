package com.systemdoc.systemdocpoc.assinatura.adapter.in.controller;

import com.systemdoc.systemdocpoc.assinatura.adapter.in.controller.dto.AssinarDocumentosRequest;
import com.systemdoc.systemdocpoc.assinatura.application.port.in.AssinarDocumentoPort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/assinaturas")
@RequiredArgsConstructor
class AssinaturaController {

    private final AssinarDocumentoPort assinarDocumentoPort;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void assinar(@Valid @RequestBody AssinarDocumentosRequest request) {
        assinarDocumentoPort.assinar(request.documentoIds());
    }
}
