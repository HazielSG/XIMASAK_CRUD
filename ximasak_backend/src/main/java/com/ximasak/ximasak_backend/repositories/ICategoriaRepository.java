package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.CategoriaModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ICategoriaRepository extends JpaRepository<CategoriaModel, Integer> {

    boolean existsByNombre(String nombre);

    List<CategoriaModel> findByActivoTrue();
}
