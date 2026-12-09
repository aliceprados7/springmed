package com.springmed.springmed.service.validacao;

import org.springframework.stereotype.Component;

import com.springmed.springmed.infra.exception.ValidacaoException;
import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;
import com.springmed.springmed.repository.ConsultaRepository;

/** Um paciente nao pode ter mais de uma consulta no mesmo dia (consultas canceladas nao contam). */
@Component
public class ValidadorPacienteSemOutraConsultaNoDia implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository consultaRepository;

    public ValidadorPacienteSemOutraConsultaNoDia(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var inicioDoDia = dados.data().toLocalDate().atStartOfDay();
        var inicioDoDiaSeguinte = inicioDoDia.plusDays(1);

        if (consultaRepository.contarDoPacienteNoPeriodo(dados.idPaciente(), inicioDoDia, inicioDoDiaSeguinte) > 0) {
            throw new ValidacaoException("Paciente já possui uma consulta agendada nesse dia");
        }
    }
}
