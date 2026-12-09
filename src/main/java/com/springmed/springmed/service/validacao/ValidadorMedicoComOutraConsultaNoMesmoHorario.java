package com.springmed.springmed.service.validacao;

import org.springframework.stereotype.Component;

import com.springmed.springmed.infra.exception.ValidacaoException;
import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;
import com.springmed.springmed.repository.ConsultaRepository;

/**
 * O medico nao pode ter duas consultas no mesmo horario. Como cada consulta dura 1 hora, qualquer consulta
 * que comece a menos de 1 hora (antes ou depois) do novo horario tambem conflita.
 */
@Component
public class ValidadorMedicoComOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository consultaRepository;

    public ValidadorMedicoComOutraConsultaNoMesmoHorario(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }

        var inicio = dados.data().minusHours(1);
        var fim = dados.data().plusHours(1);

        if (consultaRepository.contarDoMedicoEntre(dados.idMedico(), inicio, fim) > 0) {
            throw new ValidacaoException("Médico já possui outra consulta agendada nesse horário");
        }
    }
}
