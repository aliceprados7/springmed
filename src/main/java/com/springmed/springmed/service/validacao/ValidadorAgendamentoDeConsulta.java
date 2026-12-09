package com.springmed.springmed.service.validacao;

import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;

/** Cada regra de negocio do agendamento e uma implementacao desta interface. */
public interface ValidadorAgendamentoDeConsulta {

    void validar(DadosAgendamentoConsulta dados);
}
