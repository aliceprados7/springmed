package com.springmed.springmed.model.dto;

import java.time.LocalDateTime;

import com.springmed.springmed.enums.MotivoCancelamento;
import com.springmed.springmed.model.entity.Consulta;

/** cancelada = true e motivoCancelamento preenchido identificam as consultas canceladas. */
public record DadosListagemConsulta(
    Long id,
    String paciente,
    String medico,
    LocalDateTime data,
    boolean cancelada,
    MotivoCancelamento motivoCancelamento
) {

    public DadosListagemConsulta(Consulta consulta) {
        this(consulta.getId(),
             consulta.getPaciente().getNome(),
             consulta.getMedico().getNome(),
             consulta.getData(),
             consulta.isCancelada(),
             consulta.getMotivoCancelamento());
    }
}
