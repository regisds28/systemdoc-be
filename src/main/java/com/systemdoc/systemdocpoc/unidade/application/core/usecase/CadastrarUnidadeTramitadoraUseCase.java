package com.systemdoc.systemdocpoc.unidade.application.core.usecase;

import com.systemdoc.systemdocpoc.unidade.application.port.in.CadastrarUnidadeTramitadoraPort;
import com.systemdoc.systemdocpoc.unidade.application.port.out.UnidadeTramitadoraRepositoryPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class CadastrarUnidadeTramitadoraUseCase implements CadastrarUnidadeTramitadoraPort {

    private final UnidadeTramitadoraRepositoryPort unidadeRepository;

    @Override
    public UnidadeTramitadora cadastrar(String sigla, String nome) {
        return unidadeRepository.save(new UnidadeTramitadora(sigla, nome));
    }
}
