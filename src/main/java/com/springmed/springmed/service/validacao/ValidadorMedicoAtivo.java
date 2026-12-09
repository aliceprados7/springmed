package com.springmed.springmed.service.validacao;

import org.springframework.stereotype.Component;

import com.springmed.springmed.infra.exception.RecursoNaoEncontradoException;
import com.springmed.springmed.infra.exception.ValidacaoException;
import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;
import com.springmed.springmed.repository.MedicoRepository;

/** So valida quando o medico foi informado; sem medico, o sistema escolhe entre os ativos. */
@Component
public class ValidadorMedicoAtivo implements ValidadorAgendamentoDeConsulta {

    private final MedicoRepository medicoRepository;

    public ValidadorMedicoAtivo(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }

        var medico = medicoRepository.findById(dados.idMedico())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Médico não encontrado"));

        if (!medico.isAtivo()) {
            throw new ValidacaoException("Consulta não pode ser agendada com médico inativo");
        }
    }
}
