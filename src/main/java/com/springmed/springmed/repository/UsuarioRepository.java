package com.springmed.springmed.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.springmed.springmed.model.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);
}
