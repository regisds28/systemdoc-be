package com.systemdoc.systemdocpoc.leitura.internal.areceber;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceberApi;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class DocumentoAReceberApiAdapter implements DocumentoAReceberApi {

    private final DocumentoAReceberRepository documentoAReceberRepository;

    @Override
    public List<DocumentoAReceber> listarDocumentosAReceber(UUID unidadeDestinoId) {
        return documentoAReceberRepository.buscarPorUnidade(unidadeDestinoId);
    }
}
