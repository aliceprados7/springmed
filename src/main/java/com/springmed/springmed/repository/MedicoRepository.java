package com.springmed.springmed.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springmed.springmed.model.entity.Medico;

public interface MedicoRepository extends JpaRepository<Medico, Long>{

    Page<Medico> findAllByAtivoTrue(Pageable paginacao);

    /** Medicos ativos sem consulta (nao cancelada) que se sobreponha ao intervalo (inicio, fim). */
    @Query("""
        select m from Medico m
        where m.ativo = true
          and m.id not in (
            select c.medico.id from Consulta c
            where c.motivoCancelamento is null
              and c.data > :inicio and c.data < :fim
          )
        """)
    List<Medico> findMedicosLivres(@Param("inicio") LocalDateTime inicio,
                                   @Param("fim") LocalDateTime fim);
}
