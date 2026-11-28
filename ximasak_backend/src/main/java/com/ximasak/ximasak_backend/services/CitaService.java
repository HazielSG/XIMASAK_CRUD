package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.CitaModel;
import com.ximasak.ximasak_backend.repositories.ICitaRepository;
import com.ximasak.ximasak_backend.repositories.IClienteRepository;
import com.ximasak.ximasak_backend.repositories.ITecnicoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CitaService {

    private final ICitaRepository citaRepository;
    private final IClienteRepository clienteRepository;
    private final ITecnicoRepository tecnicoRepository;

    public CitaService(ICitaRepository citaRepository,
                       IClienteRepository clienteRepository,
                       ITecnicoRepository tecnicoRepository) {
        this.citaRepository = citaRepository;
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
    }

    public List<CitaModel> listar() {
        return citaRepository.findAllByOrderByFechaCitaDescHoraCitaDesc();
    }

    public List<CitaModel> listarPorEstado(String estado) {
        return citaRepository.findByEstado(estado);
    }

    public List<CitaModel> listarPorFecha(LocalDate fecha) {
        return citaRepository.findByFechaCitaOrderByHoraCitaAsc(fecha);
    }

    public CitaModel buscar(Integer id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la cita con id " + id));
    }

    public CitaModel registrar(CitaModel cita) {
        cita.setIdCita(null);

        validarReferencias(cita);
        validarDisponibilidad(cita, null);

        if (cita.getEstado() == null || cita.getEstado().isBlank()) {
            cita.setEstado("Programada");
        }
        if (cita.getCodigoCita() == null || cita.getCodigoCita().isBlank()) {
            cita.setCodigoCita(generarCodigo());
        }

        return citaRepository.save(cita);
    }

    public CitaModel actualizar(Integer id, CitaModel cita) {
        CitaModel registrada = buscar(id);

        validarReferencias(cita);
        validarDisponibilidad(cita, id);

        registrada.setIdCliente(cita.getIdCliente());
        registrada.setIdTecnico(cita.getIdTecnico());
        registrada.setFechaCita(cita.getFechaCita());
        registrada.setHoraCita(cita.getHoraCita());
        registrada.setTipoServicio(cita.getTipoServicio());
        registrada.setDescripcionProblema(cita.getDescripcionProblema());
        registrada.setEstado(cita.getEstado() == null || cita.getEstado().isBlank()
                ? registrada.getEstado() : cita.getEstado());

        return citaRepository.save(registrada);
    }

    public CitaModel cambiarEstado(Integer id, String estado) {
        CitaModel cita = buscar(id);

        List<String> permitidos = List.of("Programada", "Reprogramada", "Atendida", "Cancelada");
        if (estado == null || !permitidos.contains(estado)) {
            throw new ReglaNegocioException("El estado debe ser uno de: " + String.join(", ", permitidos));
        }

        cita.setEstado(estado);
        return citaRepository.save(cita);
    }

    public void eliminar(Integer id) {
        citaRepository.delete(buscar(id));
    }

    private void validarReferencias(CitaModel cita) {
        if (!clienteRepository.existsById(cita.getIdCliente())) {
            throw new ReglaNegocioException("El cliente seleccionado no existe.");
        }
        if (cita.getIdTecnico() != null && !tecnicoRepository.existsById(cita.getIdTecnico())) {
            throw new ReglaNegocioException("El tecnico seleccionado no existe.");
        }
    }

    // Evita que un tecnico tenga dos citas programadas en la misma fecha y hora
    private void validarDisponibilidad(CitaModel cita, Integer idActual) {
        if (cita.getIdTecnico() == null) {
            return;
        }

        boolean ocupado = citaRepository
                .findByIdTecnicoAndFechaCitaAndHoraCita(cita.getIdTecnico(), cita.getFechaCita(), cita.getHoraCita())
                .stream()
                .filter(registrada -> idActual == null || !registrada.getIdCita().equals(idActual))
                .anyMatch(registrada -> !"Cancelada".equals(registrada.getEstado()));

        if (ocupado) {
            throw new ReglaNegocioException(
                    "El tecnico ya tiene una cita programada en esa fecha y hora.");
        }
    }

    private String generarCodigo() {
        long correlativo = citaRepository.count() + 1;
        String codigo = String.format("CIT-%04d", correlativo);

        while (citaRepository.existsByCodigoCita(codigo)) {
            correlativo++;
            codigo = String.format("CIT-%04d", correlativo);
        }
        return codigo;
    }
}
