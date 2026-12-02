package com.systemdoc.systemdocpoc.unidade.application.port.in;

import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ListarUnidadesTramitadorasAtivasPort {

    Page<UnidadeTramitadora> listarAtivas(Pageable pageable);
}
