package com.springmed.springmed.service.validacao;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

import com.springmed.springmed.infra.exception.ValidacaoException;
import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;

/** Clinica funciona de segunda a sabado, das 07:00 as 19:00. Como a consulta dura 1h, o ultimo inicio e 18:00. */
@Component
public class ValidadorHorarioFuncionamentoClinica implements ValidadorAgendamentoDeConsulta {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime ULTIMO_INICIO = LocalTime.of(18, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var data = dados.data();
        var domingo = data.getDayOfWeek() == DayOfWeek.SUNDAY;
        var hora = data.toLocalTime();

        if (domingo || hora.isBefore(ABERTURA) || hora.isAfter(ULTIMO_INICIO)) {
            throw new ValidacaoException(
                "Consulta fora do horário de funcionamento da clínica (segunda a sábado, das 07:00 às 19:00)");
        }
    }
}
