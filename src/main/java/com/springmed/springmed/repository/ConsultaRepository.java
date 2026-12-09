package com.springmed.springmed.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springmed.springmed.model.entity.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    @Override
    @EntityGraph(attributePaths = {"medico", "paciente"})
    Page<Consulta> findAll(Pageable pageable);

    /** Consultas NAO canceladas do paciente entre inicio (inclusive) e fim (exclusivo). */
    @Query("""
        select count(c) from Consulta c
        where c.paciente.id = :pacienteId
          and c.motivoCancelamento is null
          and c.data >= :inicio and c.data < :fim
        """)
    long contarDoPacienteNoPeriodo(@Param("pacienteId") Long pacienteId,
                                   @Param("inicio") LocalDateTime inicio,
                                   @Param("fim") LocalDateTime fim);

    /** Consultas NAO canceladas do medico entre inicio e fim, ambos exclusivos. */
    @Query("""
        select count(c) from Consulta c
        where c.medico.id = :medicoId
          and c.motivoCancelamento is null
          and c.data > :inicio and c.data < :fim
        """)
    long contarDoMedicoEntre(@Param("medicoId") Long medicoId,
                             @Param("inicio") LocalDateTime inicio,
                             @Param("fim") LocalDateTime fim);
}
