package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.UsuarioModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IUsuarioRepository extends JpaRepository<UsuarioModel, Integer> {

    Optional<UsuarioModel> findByUsernameAndActivoTrue(String username);

    boolean existsByUsername(String username);
}