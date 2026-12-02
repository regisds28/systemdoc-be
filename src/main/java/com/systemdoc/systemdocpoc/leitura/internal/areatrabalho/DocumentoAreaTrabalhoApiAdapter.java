package com.systemdoc.systemdocpoc.leitura.internal.areatrabalho;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalhoApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class DocumentoAreaTrabalhoApiAdapter implements DocumentoAreaTrabalhoApi {

    private final DocumentoAreaTrabalhoRepository documentoAreaTrabalhoRepository;

    @Override
    public List<DocumentoAreaTrabalho> listarDocumentosAreaTrabalho(UUID unidadeId) {
        return documentoAreaTrabalhoRepository.buscarPorUnidade(unidadeId);
    }
}
