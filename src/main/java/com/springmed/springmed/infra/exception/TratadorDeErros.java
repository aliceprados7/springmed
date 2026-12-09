package com.springmed.springmed.infra.exception;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
public class TratadorDeErros {

    /** Id inexistente nos CRUDs de medico e paciente (getReferenceById): 404 sem corpo. */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Void> tratarErro404() {
        return ResponseEntity.notFound().build();
    }

    /** Id inexistente nas consultas: 404 com mensagem dizendo qual id nao existe. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<DadosErroMensagem> tratarRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(404).body(new DadosErroMensagem(ex.getMessage()));
    }

    /** Erros de validacao de campo: lista de campos e mensagens. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<DadosErroValidacao>> tratarErro400(MethodArgumentNotValidException ex) {
        var erros = ex.getFieldErrors().stream().map(DadosErroValidacao::new).toList();
        return ResponseEntity.badRequest().body(erros);
    }

    /** Regras de negocio violadas: 400 com {"mensagem": "..."}. */
    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<DadosErroMensagem> tratarRegraDeNegocio(ValidacaoException ex) {
        return ResponseEntity.badRequest().body(new DadosErroMensagem(ex.getMessage()));
    }

    /** Os metodos atualizarInformacoes das entidades lancam IllegalArgumentException para campo em branco. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<DadosErroMensagem> tratarArgumentoInvalido(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new DadosErroMensagem(ex.getMessage()));
    }

    /** JSON malformado, data em formato errado, motivo fora do enum etc. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<DadosErroMensagem> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
            .body(new DadosErroMensagem("Corpo da requisição inválido ou com valor não reconhecido"));
    }

    /** Login ou senha errados em POST /login. */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<DadosErroMensagem> tratarErroAutenticacao(AuthenticationException ex) {
        return ResponseEntity.status(401).body(new DadosErroMensagem("Login ou senha inválidos"));
    }

    public record DadosErroMensagem(String mensagem) {
    }

    public record DadosErroValidacao(String campo, String mensagem) {
        public DadosErroValidacao(org.springframework.validation.FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }
    }
}
