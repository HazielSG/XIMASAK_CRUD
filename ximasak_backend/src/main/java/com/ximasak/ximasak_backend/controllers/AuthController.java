package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.dto.LoginRequest;
import com.ximasak.ximasak_backend.dto.LoginResponse;
import com.ximasak.ximasak_backend.models.UsuarioModel;
import com.ximasak.ximasak_backend.repositories.IUsuarioRepository;
import com.ximasak.ximasak_backend.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final com.ximasak.ximasak_backend.services.AuditoriaService auditoriaService;

    public AuthController(IUsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService, com.ximasak.ximasak_backend.services.AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditoriaService = auditoriaService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest peticion) {
        Optional<UsuarioModel> encontrado = usuarioRepository
                .findByUsernameAndActivoTrue(peticion.username());

        if (encontrado.isEmpty()
                || !passwordEncoder.matches(peticion.password(), encontrado.get().getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Usuario o contraseña incorrectos"));
        }

        UsuarioModel usuario = encontrado.get();
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);
        auditoriaService.registrarSesion(usuario.getUsername(), usuario.getRol(), "LOGIN");

        return ResponseEntity.ok(new LoginResponse(
                jwtService.generar(usuario),
                usuario.getUsername(),
                usuario.getRol(),
                usuario.getIdTecnico()
        ));
    }

    /**
     * El frontend consulta este endpoint cada 5 segundos.
     * La validación JWT comprueba en MySQL que el usuario siga activo.
     */
    @GetMapping("/estado")
    public ResponseEntity<Map<String, Boolean>> estadoSesion() {
        return ResponseEntity.ok(Map.of("activo", true));
    }
}
