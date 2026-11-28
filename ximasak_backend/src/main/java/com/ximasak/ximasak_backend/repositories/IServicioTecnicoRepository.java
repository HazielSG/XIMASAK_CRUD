package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.ServicioTecnicoModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IServicioTecnicoRepository extends JpaRepository<ServicioTecnicoModel, Integer> {

    List<ServicioTecnicoModel> findByEstado(String estado);

    List<ServicioTecnicoModel> findByIdCliente(Integer idCliente);

    List<ServicioTecnicoModel> findAllByOrderByIdServicioDesc();

    long countByEstado(String estado);
}
