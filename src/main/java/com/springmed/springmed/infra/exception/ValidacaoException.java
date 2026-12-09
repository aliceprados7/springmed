package com.springmed.springmed.infra.exception;

/** Violacao de regra de negocio (vira 400 Bad Request com {"mensagem": "..."}). */
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
