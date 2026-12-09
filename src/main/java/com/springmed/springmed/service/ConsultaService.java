package com.springmed.springmed.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springmed.springmed.infra.exception.RecursoNaoEncontradoException;
import com.springmed.springmed.infra.exception.ValidacaoException;
import com.springmed.springmed.model.dto.DadosAgendamentoConsulta;
import com.springmed.springmed.model.dto.DadosCancelamentoConsulta;
import com.springmed.springmed.model.dto.DadosDetalhamentoConsulta;
import com.springmed.springmed.model.dto.DadosListagemConsulta;
import com.springmed.springmed.model.entity.Consulta;
import com.springmed.springmed.model.entity.Medico;
import com.springmed.springmed.repository.ConsultaRepository;
import com.springmed.springmed.repository.MedicoRepository;
import com.springmed.springmed.repository.PacienteRepository;
import com.springmed.springmed.service.validacao.ValidadorAgendamentoDeConsulta;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final List<ValidadorAgendamentoDeConsulta> validadores;
    private final Clock clock;

    public ConsultaService(ConsultaRepository consultaRepository,
                           MedicoRepository medicoRepository,
                           PacienteRepository pacienteRepository,
                           List<ValidadorAgendamentoDeConsulta> validadores,
                           Clock clock) {
        this.consultaRepository = consultaRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.validadores = validadores;
        this.clock = clock;
    }

    @Transactional
    public DadosDetalhamentoConsulta agendar(DadosAgendamentoConsulta dados) {
        if (!pacienteRepository.existsById(dados.idPaciente())) {
            throw new RecursoNaoEncontradoException("Paciente não encontrado");
        }
        if (dados.idMedico() != null && !medicoRepository.existsById(dados.idMedico())) {
            throw new RecursoNaoEncontradoException("Médico não encontrado");
        }

        validadores.forEach(validador -> validador.validar(dados));

        var medico = escolherMedico(dados);
        var paciente = pacienteRepository.getReferenceById(dados.idPaciente());

        var consulta = new Consulta(medico, paciente, dados.data());
        consultaRepository.save(consulta);

        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        var consulta = consultaRepository.findById(dados.idConsulta())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta não encontrada"));

        if (consulta.isCancelada()) {
            throw new ValidacaoException("Consulta já está cancelada");
        }

        var limite = LocalDateTime.now(clock).plusHours(24);
        if (consulta.getData().isBefore(limite)) {
            throw new ValidacaoException("Consulta somente pode ser cancelada com antecedência mínima de 24 horas");
        }

        consulta.cancelar(dados.motivo());
    }

    @Transactional(readOnly = true)
    public Page<DadosListagemConsulta> listar(Pageable paginacao) {
        return consultaRepository.findAll(paginacao).map(DadosListagemConsulta::new);
    }

    @Transactional(readOnly = true)
    public DadosDetalhamentoConsulta detalhar(Long id) {
        var consulta = consultaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta não encontrada"));
        return new DadosDetalhamentoConsulta(consulta);
    }

    private Medico escolherMedico(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() != null) {
            return medicoRepository.getReferenceById(dados.idMedico());
        }

        var livres = medicoRepository.findMedicosLivres(dados.data().minusHours(1), dados.data().plusHours(1));
        if (livres.isEmpty()) {
            throw new ValidacaoException("Não há médico disponível nessa data/hora");
        }
        return livres.get(ThreadLocalRandom.current().nextInt(livres.size()));
    }
}
