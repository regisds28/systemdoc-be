package com.systemdoc.systemdocpoc.documento.adapter.in.web;

import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoInvalidoException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoProtocoloDuplicadoException;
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

@RestControllerAdvice(basePackageClasses = DocumentoController.class)
class DocumentoControllerAdvice {

    private static final String DETAIL_PADRAO_REQUISICAO_INVALIDA = "Falha de validação da requisição";

    @ExceptionHandler(DocumentoProtocoloDuplicadoException.class)
    ProblemDetail handleConflict(DocumentoProtocoloDuplicadoException exception) {
        return conflict(exception.getMessage());
    }

    @ExceptionHandler(DocumentoInvalidoException.class)
    ProblemDetail handleBadRequest(DocumentoInvalidoException exception) {
        return badRequest(exception.getMessage());
    }

    @ExceptionHandler(DocumentoNaoEncontradoException.class)
    ProblemDetail handleNotFound(DocumentoNaoEncontradoException exception) {
        return notFound(exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        return badRequest(primeiraMensagem(
                exception.getBindingResult().getAllErrors().stream()
                        .map(MessageSourceResolvable.class::cast)
        ));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ProblemDetail handleHandlerMethodValidation(HandlerMethodValidationException exception) {
        return badRequest(primeiraMensagem(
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

    private ProblemDetail conflict(String detail) {
        return problemDetail(HttpStatus.CONFLICT, "Conflito", detail);
    }

    private ProblemDetail problemDetail(HttpStatus status, String title, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        return problemDetail;
    }

    private String primeiraMensagem(Stream<MessageSourceResolvable> errors) {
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
