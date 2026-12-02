package com.systemdoc.systemdocpoc.unidade.adapter.in.controller;

import com.systemdoc.systemdocpoc.unidade.adapter.in.controller.dto.CadastrarUnidadeRequest;
import com.systemdoc.systemdocpoc.unidade.adapter.in.controller.dto.UnidadeResponse;
import com.systemdoc.systemdocpoc.unidade.application.port.in.BuscarUnidadeTramitadoraPort;
import com.systemdoc.systemdocpoc.unidade.application.port.in.CadastrarUnidadeTramitadoraPort;
import com.systemdoc.systemdocpoc.unidade.application.port.in.ListarUnidadesTramitadorasAtivasPort;
import com.systemdoc.systemdocpoc.unidade.application.core.domain.UnidadeTramitadora;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/unidades-tramitadoras")
@RequiredArgsConstructor
class UnidadeTramitadoraController {

    private final CadastrarUnidadeTramitadoraPort cadastrarUnidadeTramitadoraPort;
    private final BuscarUnidadeTramitadoraPort buscarUnidadeTramitadoraPort;
    private final ListarUnidadesTramitadorasAtivasPort listarUnidadesTramitadorasAtivasPort;

    @PostMapping
    ResponseEntity<UnidadeResponse> cadastrar(@Valid @RequestBody CadastrarUnidadeRequest request,
                                              UriComponentsBuilder uriBuilder) {
        UnidadeResponse response = UnidadeResponse.from(cadastrarUnidadeTramitadoraPort.cadastrar(
                request.sigla(),
                request.nome()
        ));

        return ResponseEntity.created(uriBuilder.path("/unidades-tramitadoras/{unidadeId}")
                        .buildAndExpand(response.id())
                        .toUri())
                .body(response);
    }

    @GetMapping("/{unidadeId}")
    UnidadeResponse buscar(@PathVariable UUID unidadeId) {
        return UnidadeResponse.from(buscarUnidadeTramitadoraPort.buscar(unidadeId));
    }

    @GetMapping
    PaginaUnidadesResponse listarAtivas(
            @RequestParam(defaultValue = "0")
            @PositiveOrZero(message = "page deve ser maior ou igual a zero")
            int page,
            @RequestParam(defaultValue = "20")
            @Positive(message = "size deve ser maior que zero")
            @Max(value = 100, message = "size deve ser menor ou igual a 100")
            int size) {
        Page<UnidadeTramitadora> unidades = listarUnidadesTramitadorasAtivasPort.listarAtivas(PageRequest.of(
                page,
                size,
                Sort.by(Sort.Order.asc("nome"), Sort.Order.asc("id"))
        ));

        return PaginaUnidadesResponse.from(unidades);
    }

    record PaginaUnidadesResponse(List<UnidadeResponse> content,
                                  int page,
                                  int size,
                                  long totalElements,
                                  int totalPages) {

        static PaginaUnidadesResponse from(Page<UnidadeTramitadora> unidades) {
            return new PaginaUnidadesResponse(
                    unidades.getContent().stream()
                            .map(UnidadeResponse::from)
                            .toList(),
                    unidades.getNumber(),
                    unidades.getSize(),
                    unidades.getTotalElements(),
                    unidades.getTotalPages()
            );
        }
    }
}
