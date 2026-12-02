package com.systemdoc.systemdocpoc.leitura.internal.arquivado;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivadoApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class DocumentoArquivadoAdapter implements DocumentoArquivadoApi {

    private final DocumentoArquivadoRepository documentoArquivadoRepository;

    @Override
    public List<DocumentoArquivado> listarDocumentosArquivados(UUID unidadeId) {
        return documentoArquivadoRepository.buscarPorUnidade(unidadeId);
    }
}
