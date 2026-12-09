package com.springmed.springmed.service.validacao;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.springmed.springmed.infra.exception.ValidacaoException;
import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;

/** A consulta precisa ser agendada com pelo menos 30 minutos de antecedencia. */
@Component
public class ValidadorAntecedenciaMinima implements ValidadorAgendamentoDeConsulta {

    private final Clock clock;

    public ValidadorAntecedenciaMinima(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var agora = LocalDateTime.now(clock);
        var diferencaEmMinutos = Duration.between(agora, dados.data()).toMinutes();

        if (diferencaEmMinutos < 30) {
            throw new ValidacaoException("Consulta deve ser agendada com antecedência mínima de 30 minutos");
        }
    }
}
