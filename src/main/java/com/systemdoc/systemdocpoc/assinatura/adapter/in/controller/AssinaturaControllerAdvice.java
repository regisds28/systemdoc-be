package com.systemdoc.systemdocpoc.assinatura.adapter.in.controller;

import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaInvalidoException;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaInvalidoException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.Objects;
import java.util.stream.Stream;

@RestControllerAdvice(basePackageClasses = AssinaturaController.class)
class AssinaturaControllerAdvice {

    private static final String DETAIL_PADRAO_REQUISICAO_INVALIDA = "Falha de validação da requisição";

    @ExceptionHandler(DocumentoParaAssinaturaNaoEncontradoException.class)
    ProblemDetail handleNotFound(DocumentoParaAssinaturaNaoEncontradoException exception) {
        return notFound(exception.getMessage());
    }

    @ExceptionHandler(DocumentoParaAssinaturaInvalidoException.class)
    ProblemDetail handleBadRequest(DocumentoParaAssinaturaInvalidoException exception) {
        return badRequest(exception.getMessage());
    }

    @ExceptionHandler(DocumentoParaCancelarAssinaturaNaoEncontradoException.class)
    ProblemDetail handleNotFound(DocumentoParaCancelarAssinaturaNaoEncontradoException exception) {
        return notFound(exception.getMessage());
    }

    @ExceptionHandler(DocumentoParaCancelarAssinaturaInvalidoException.class)
    ProblemDetail handleBadRequest(DocumentoParaCancelarAssinaturaInvalidoException exception) {
        return badRequest(exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        return badRequest(formatarMensagem(
                exception.getBindingResult().getAllErrors().stream()
                        .map(MessageSourceResolvable.class::cast)
        ));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ProblemDetail handleHandlerMethodValidation(HandlerMethodValidationException exception) {
        return badRequest(formatarMensagem(
                exception.getParameterValidationResults().stream()
                        .flatMap(this::extrairErrosDeValidacao)
        ));
    }

    private ProblemDetail badRequest(String detail) {
        return problemDetail(HttpStatus.BAD_REQUEST, "Requisição inválida", detail);
    }

    private ProblemDetail notFound(String detail) {
        return problemDetail(HttpStatus.NOT_FOUND, "Recurso não encontrado", detail);
    }

    private ProblemDetail problemDetail(HttpStatus status, String title, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        return problemDetail;
    }

    private String formatarMensagem(Stream<MessageSourceResolvable> errors) {
        return errors
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(DETAIL_PADRAO_REQUISICAO_INVALIDA);
    }

    private Stream<MessageSourceResolvable> extrairErrosDeValidacao(ParameterValidationResult result) {
        if (result instanceof ParameterErrors errors) {
            return errors.getAllErrors().stream().map(MessageSourceResolvable.class::cast);
        }

        return result.getResolvableErrors().stream();
    }
}
