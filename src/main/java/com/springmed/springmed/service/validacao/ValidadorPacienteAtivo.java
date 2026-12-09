package com.springmed.springmed.service.validacao;

import org.springframework.stereotype.Component;

import com.springmed.springmed.infra.exception.RecursoNaoEncontradoException;
import com.springmed.springmed.infra.exception.ValidacaoException;
import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;
import com.springmed.springmed.repository.PacienteRepository;

@Component
public class ValidadorPacienteAtivo implements ValidadorAgendamentoDeConsulta {

    private final PacienteRepository pacienteRepository;

    public ValidadorPacienteAtivo(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var paciente = pacienteRepository.findById(dados.idPaciente())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado"));

        if (!paciente.isAtivo()) {
            throw new ValidacaoException("Consulta não pode ser agendada com paciente inativo");
        }
    }
}
