package com.springmed.springmed.model.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/** idMedico e opcional: se vier nulo, o sistema escolhe um medico disponivel. */
public record DadosAgendamentoConsulta(
    Long idMedico,
    @NotNull Long idPaciente,
    @NotNull LocalDateTime data
) {

}
