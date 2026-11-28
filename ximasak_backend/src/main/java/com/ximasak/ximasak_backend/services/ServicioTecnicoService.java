package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.CitaModel;
import com.ximasak.ximasak_backend.models.ServicioTecnicoModel;
import com.ximasak.ximasak_backend.repositories.ICitaRepository;
import com.ximasak.ximasak_backend.repositories.IClienteRepository;
import com.ximasak.ximasak_backend.repositories.IMovimientoStockRepository;
import com.ximasak.ximasak_backend.repositories.IServicioTecnicoRepository;
import com.ximasak.ximasak_backend.repositories.ITecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServicioTecnicoService {

    private final IServicioTecnicoRepository servicioRepository;
    private final IClienteRepository clienteRepository;
    private final ITecnicoRepository tecnicoRepository;
    private final ICitaRepository citaRepository;
    private final IMovimientoStockRepository movimientoRepository;

    public ServicioTecnicoService(IServicioTecnicoRepository servicioRepository,
                                  IClienteRepository clienteRepository,
                                  ITecnicoRepository tecnicoRepository,
                                  ICitaRepository citaRepository,
                                  IMovimientoStockRepository movimientoRepository) {
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.citaRepository = citaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    public List<ServicioTecnicoModel> listar() {
        return servicioRepository.findAllByOrderByIdServicioDesc();
    }

    public List<ServicioTecnicoModel> listarPorEstado(String estado) {
        return servicioRepository.findByEstado(estado);
    }

    public ServicioTecnicoModel buscar(Integer id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el servicio con id " + id));
    }

    @Transactional
    public ServicioTecnicoModel registrar(ServicioTecnicoModel servicio) {
        servicio.setIdServicio(null);

        validarReferencias(servicio);
        aplicarFechasPorEstado(servicio);

        ServicioTecnicoModel guardado = servicioRepository.save(servicio);

        // Al atender un servicio originado en una cita, la cita queda como atendida
        if (guardado.getIdCita() != null) {
            citaRepository.findById(guardado.getIdCita()).ifPresent(cita -> {
                if (!"Cancelada".equals(cita.getEstado())) {
                    cita.setEstado("Atendida");
                    citaRepository.save(cita);
                }
            });
        }

        return guardado;
    }

    public ServicioTecnicoModel actualizar(Integer id, ServicioTecnicoModel servicio) {
        ServicioTecnicoModel registrado = buscar(id);

        validarReferencias(servicio);

        registrado.setIdCita(servicio.getIdCita());
        registrado.setIdCliente(servicio.getIdCliente());
        registrado.setIdTecnico(servicio.getIdTecnico());
        registrado.setEquipo(servicio.getEquipo());
        registrado.setDiagnostico(servicio.getDiagnostico());
        registrado.setSolucion(servicio.getSolucion());
        registrado.setEstado(servicio.getEstado());
        registrado.setFechaInicio(servicio.getFechaInicio());
        registrado.setFechaFin(servicio.getFechaFin());
        registrado.setCostoServicio(servicio.getCostoServicio());

        aplicarFechasPorEstado(registrado);

        return servicioRepository.save(registrado);
    }

    public void eliminar(Integer id) {
        ServicioTecnicoModel servicio = buscar(id);

        boolean tieneRepuestos = movimientoRepository.findAll().stream()
                .anyMatch(movimiento -> id.equals(movimiento.getIdServicio()));

        if (tieneRepuestos) {
            throw new ReglaNegocioException(
                    "No se puede eliminar el servicio porque tiene repuestos asignados en el stock.");
        }

        servicioRepository.delete(servicio);
    }

    private void validarReferencias(ServicioTecnicoModel servicio) {
        if (!clienteRepository.existsById(servicio.getIdCliente())) {
            throw new ReglaNegocioException("El cliente seleccionado no existe.");
        }
        if (servicio.getIdTecnico() != null && !tecnicoRepository.existsById(servicio.getIdTecnico())) {
            throw new ReglaNegocioException("El tecnico seleccionado no existe.");
        }
        if (servicio.getIdCita() != null) {
            CitaModel cita = citaRepository.findById(servicio.getIdCita())
                    .orElseThrow(() -> new ReglaNegocioException("La cita seleccionada no existe."));

            if (!cita.getIdCliente().equals(servicio.getIdCliente())) {
                throw new ReglaNegocioException("La cita seleccionada pertenece a otro cliente.");
            }
        }
        if (servicio.getFechaInicio() != null && servicio.getFechaFin() != null
                && servicio.getFechaFin().isBefore(servicio.getFechaInicio())) {
            throw new ReglaNegocioException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
    }

    private void aplicarFechasPorEstado(ServicioTecnicoModel servicio) {
        String estado = servicio.getEstado();

        if ("En proceso".equals(estado) && servicio.getFechaInicio() == null) {
            servicio.setFechaInicio(LocalDateTime.now());
        }
        if (("Finalizado".equals(estado) || "Entregado".equals(estado)) && servicio.getFechaFin() == null) {
            if (servicio.getFechaInicio() == null) {
                servicio.setFechaInicio(LocalDateTime.now());
            }
            servicio.setFechaFin(LocalDateTime.now());
        }
    }
}
