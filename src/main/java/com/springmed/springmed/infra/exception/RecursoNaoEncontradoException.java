package com.springmed.springmed.infra.exception;

/** Id inexistente (vira 404 Not Found). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
