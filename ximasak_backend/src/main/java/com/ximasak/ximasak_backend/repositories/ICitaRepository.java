package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.CitaModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ICitaRepository extends JpaRepository<CitaModel, Integer> {

    List<CitaModel> findByEstado(String estado);

    List<CitaModel> findByIdCliente(Integer idCliente);

    List<CitaModel> findByFechaCitaOrderByHoraCitaAsc(LocalDate fechaCita);

    List<CitaModel> findAllByOrderByFechaCitaDescHoraCitaDesc();

    long countByEstado(String estado);

    boolean existsByCodigoCita(String codigoCita);

    // Valida que un tecnico no tenga dos citas a la misma fecha y hora
    List<CitaModel> findByIdTecnicoAndFechaCitaAndHoraCita(Integer idTecnico, LocalDate fechaCita, LocalTime horaCita);
}
