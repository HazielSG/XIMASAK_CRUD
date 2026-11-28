package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.dto.UsuarioRequest;
import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.UsuarioModel;
import com.ximasak.ximasak_backend.repositories.ITecnicoRepository;
import com.ximasak.ximasak_backend.repositories.IUsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Solo el administrador (ver SecurityConfig)
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final IUsuarioRepository usuarioRepository;
    private final ITecnicoRepository tecnicoRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.ximasak.ximasak_backend.services.AuditoriaService auditoriaService;

    public UsuarioController(IUsuarioRepository usuarioRepository,
                             ITecnicoRepository tecnicoRepository,
                             PasswordEncoder passwordEncoder, com.ximasak.ximasak_backend.services.AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public List<UsuarioModel> listar() {
        return usuarioRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<UsuarioModel> crear(@Valid @RequestBody UsuarioRequest peticion) {
        if (!List.of("ADMIN", "TECNICO").contains(peticion.rol())) {
            throw new ReglaNegocioException("El rol debe ser ADMIN o TECNICO.");
        }
        if (usuarioRepository.existsByUsername(peticion.username())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese nombre.");
        }
        if ("TECNICO".equals(peticion.rol())) {
            if (peticion.idTecnico() == null || !tecnicoRepository.existsById(peticion.idTecnico())) {
                throw new ReglaNegocioException("Un usuario TECNICO debe estar asociado a un tecnico existente.");
            }
        }

        UsuarioModel usuario = new UsuarioModel();
        usuario.setUsername(peticion.username());
        usuario.setPasswordHash(passwordEncoder.encode(peticion.password()));
        usuario.setRol(peticion.rol());
        usuario.setIdTecnico("TECNICO".equals(peticion.rol()) ? peticion.idTecnico() : null);
        usuario.setActivo(true);

        UsuarioModel guardado = usuarioRepository.save(usuario);
        auditoriaService.registrarAccionActual("CREAR", "Usuarios",
                "Se creó el usuario " + guardado.getUsername() + ". Rol: " + guardado.getRol()
                        + "; ID de técnico asociado: " + (guardado.getIdTecnico() == null ? "No aplica" : guardado.getIdTecnico())
                        + "; Estado: Activo. La contraseña no se registra por seguridad.");
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PatchMapping("/{id}/activo")
    public UsuarioModel cambiarActivo(@PathVariable Integer id, @RequestBody Map<String, Boolean> cuerpo) {
        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
        boolean estadoAnterior = Boolean.TRUE.equals(usuario.getActivo());
        usuario.setActivo(Boolean.TRUE.equals(cuerpo.get("activo")));
        UsuarioModel actualizado = usuarioRepository.save(usuario);
        auditoriaService.registrarAccionActual("ACTUALIZAR", "Usuarios",
                "Se modificó el estado del usuario " + actualizado.getUsername()
                        + ". Estado anterior: " + (estadoAnterior ? "Activo" : "Inactivo")
                        + "; estado nuevo: " + (Boolean.TRUE.equals(actualizado.getActivo()) ? "Activo" : "Inactivo")
                        + "; rol: " + actualizado.getRol()
                        + "; ID de técnico asociado: " + (actualizado.getIdTecnico() == null ? "No aplica" : actualizado.getIdTecnico()));
        return actualizado;
    }
}