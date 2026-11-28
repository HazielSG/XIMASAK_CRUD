package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.TecnicoModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ITecnicoRepository extends JpaRepository<TecnicoModel, Integer> {

    boolean existsByTelefono(String telefono);
    boolean existsByCorreo(String correo);
    boolean existsByTelefonoAndIdTecnicoNot(String telefono, Integer idTecnico);
    boolean existsByCorreoAndIdTecnicoNot(String correo, Integer idTecnico);

    List<TecnicoModel> findByActivoTrue();
}
