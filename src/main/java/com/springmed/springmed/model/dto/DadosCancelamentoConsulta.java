package com.springmed.springmed.model.dto;

import com.springmed.springmed.enums.MotivoCancelamento;

import jakarta.validation.constraints.NotNull;

public record DadosCancelamentoConsulta(
    @NotNull Long idConsulta,
    @NotNull MotivoCancelamento motivo
) {

}
