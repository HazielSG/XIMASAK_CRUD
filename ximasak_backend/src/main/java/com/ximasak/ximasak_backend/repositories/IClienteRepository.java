package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.ClienteModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IClienteRepository extends JpaRepository<ClienteModel, Integer> {

    boolean existsByDni(String dni);

    boolean existsByTelefono(String telefono);
    boolean existsByCorreo(String correo);
    boolean existsByTelefonoAndIdClienteNot(String telefono, Integer idCliente);
    boolean existsByCorreoAndIdClienteNot(String correo, Integer idCliente);

    List<ClienteModel> findByActivoTrue();

    List<ClienteModel> findByNombresContainingOrApellidosContaining(String nombres, String apellidos);
}
