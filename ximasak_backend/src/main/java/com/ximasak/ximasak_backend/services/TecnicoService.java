package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.TecnicoModel;
import com.ximasak.ximasak_backend.repositories.ITecnicoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class TecnicoService {

    private final ITecnicoRepository tecnicoRepository;

    public TecnicoService(ITecnicoRepository tecnicoRepository) {
        this.tecnicoRepository = tecnicoRepository;
    }

    public List<TecnicoModel> listar() {
        return tecnicoRepository.findAll();
    }

    public List<TecnicoModel> listarActivos() {
        return tecnicoRepository.findByActivoTrue();
    }

    public TecnicoModel buscar(Integer id) {
        return tecnicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el tecnico con id " + id));
    }

    public TecnicoModel registrar(TecnicoModel tecnico) {
        tecnico.setIdTecnico(null);
        normalizar(tecnico);
        validarUnicidad(tecnico, null);
        return tecnicoRepository.save(tecnico);
    }

    public TecnicoModel actualizar(Integer id, TecnicoModel tecnico) {
        TecnicoModel registrado = buscar(id);
        normalizar(tecnico);
        validarUnicidad(tecnico, id);

        registrado.setNombres(tecnico.getNombres());
        registrado.setApellidos(tecnico.getApellidos());
        registrado.setEspecialidad(tecnico.getEspecialidad());
        registrado.setTelefono(tecnico.getTelefono());
        registrado.setCorreo(tecnico.getCorreo());
        registrado.setActivo(tecnico.getActivo() == null ? Boolean.TRUE : tecnico.getActivo());

        return tecnicoRepository.save(registrado);
    }

    public void eliminar(Integer id) {
        tecnicoRepository.delete(buscar(id));
    }

    private void validarUnicidad(TecnicoModel tecnico, Integer idActual) {
        if (tieneTexto(tecnico.getTelefono())) {
            boolean existe = idActual == null
                    ? tecnicoRepository.existsByTelefono(tecnico.getTelefono())
                    : tecnicoRepository.existsByTelefonoAndIdTecnicoNot(tecnico.getTelefono(), idActual);
            if (existe) {
                throw new ReglaNegocioException("Ya existe otro técnico registrado con el teléfono " + tecnico.getTelefono());
            }
        }

        if (tieneTexto(tecnico.getCorreo())) {
            boolean existe = idActual == null
                    ? tecnicoRepository.existsByCorreo(tecnico.getCorreo())
                    : tecnicoRepository.existsByCorreoAndIdTecnicoNot(tecnico.getCorreo(), idActual);
            if (existe) {
                throw new ReglaNegocioException("Ya existe otro técnico registrado con el correo " + tecnico.getCorreo());
            }
        }
    }

    private boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private void normalizar(TecnicoModel tecnico) {
        tecnico.setTelefono(normalizarTelefono(tecnico.getTelefono()));
        tecnico.setCorreo(normalizarCorreo(tecnico.getCorreo()));
        if (tecnico.getActivo() == null) {
            tecnico.setActivo(Boolean.TRUE);
        }
    }

    private String normalizarTelefono(String telefono) {
        if (!tieneTexto(telefono)) return null;
        String normalizado = telefono.trim().replaceAll("[\\s().-]", "");
        if (!normalizado.matches("^\\+?[0-9]{7,15}$")) {
            throw new ReglaNegocioException(
                    "El teléfono debe contener entre 7 y 15 dígitos y solo puede incluir un + al inicio.");
        }
        return normalizado;
    }

    private String normalizarCorreo(String correo) {
        if (!tieneTexto(correo)) return null;
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
