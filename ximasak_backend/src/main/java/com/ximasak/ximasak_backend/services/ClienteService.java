package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.ClienteModel;
import com.ximasak.ximasak_backend.repositories.IClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class ClienteService {

    private final IClienteRepository clienteRepository;

    public ClienteService(IClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<ClienteModel> listar() {
        return clienteRepository.findAll();
    }

    public List<ClienteModel> listarActivos() {
        return clienteRepository.findByActivoTrue();
    }

    public ClienteModel buscar(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente con id " + id));
    }

    public ClienteModel registrar(ClienteModel cliente) {
        cliente.setIdCliente(null);
        normalizar(cliente);
        validarUnicidad(cliente, null);

        if (tieneDni(cliente) && clienteRepository.existsByDni(cliente.getDni())) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el DNI " + cliente.getDni());
        }

        return clienteRepository.save(cliente);
    }

    public ClienteModel actualizar(Integer id, ClienteModel cliente) {
        ClienteModel registrado = buscar(id);
        normalizar(cliente);
        validarUnicidad(cliente, id);

        if (tieneDni(cliente)
                && !cliente.getDni().equals(registrado.getDni())
                && clienteRepository.existsByDni(cliente.getDni())) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el DNI " + cliente.getDni());
        }

        registrado.setNombres(cliente.getNombres());
        registrado.setApellidos(cliente.getApellidos());
        registrado.setDni(cliente.getDni());
        registrado.setTelefono(cliente.getTelefono());
        registrado.setCorreo(cliente.getCorreo());
        registrado.setDireccion(cliente.getDireccion());
        registrado.setActivo(cliente.getActivo() == null ? Boolean.TRUE : cliente.getActivo());

        return clienteRepository.save(registrado);
    }

    public void eliminar(Integer id) {
        ClienteModel cliente = buscar(id);
        clienteRepository.delete(cliente);
    }

    private void validarUnicidad(ClienteModel cliente, Integer idActual) {
        if (tieneTexto(cliente.getTelefono())) {
            boolean existe = idActual == null
                    ? clienteRepository.existsByTelefono(cliente.getTelefono())
                    : clienteRepository.existsByTelefonoAndIdClienteNot(cliente.getTelefono(), idActual);
            if (existe) {
                throw new ReglaNegocioException("Ya existe otro cliente registrado con el teléfono " + cliente.getTelefono());
            }
        }

        if (tieneTexto(cliente.getCorreo())) {
            boolean existe = idActual == null
                    ? clienteRepository.existsByCorreo(cliente.getCorreo())
                    : clienteRepository.existsByCorreoAndIdClienteNot(cliente.getCorreo(), idActual);
            if (existe) {
                throw new ReglaNegocioException("Ya existe otro cliente registrado con el correo " + cliente.getCorreo());
            }
        }
    }

    private boolean tieneDni(ClienteModel cliente) {
        return tieneTexto(cliente.getDni());
    }

    private boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private void normalizar(ClienteModel cliente) {
        if (cliente.getDni() != null && cliente.getDni().isBlank()) {
            cliente.setDni(null);
        } else if (cliente.getDni() != null) {
            cliente.setDni(cliente.getDni().trim());
        }

        cliente.setTelefono(normalizarTelefono(cliente.getTelefono()));
        cliente.setCorreo(normalizarCorreo(cliente.getCorreo()));

        if (cliente.getActivo() == null) {
            cliente.setActivo(Boolean.TRUE);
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
