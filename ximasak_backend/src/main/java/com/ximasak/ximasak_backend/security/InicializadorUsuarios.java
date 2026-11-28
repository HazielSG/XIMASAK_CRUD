package com.ximasak.ximasak_backend.security;

import com.ximasak.ximasak_backend.models.UsuarioModel;
import com.ximasak.ximasak_backend.repositories.ITecnicoRepository;
import com.ximasak.ximasak_backend.repositories.IUsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea las cuentas iniciales que falten al iniciar la aplicación.
 * Las contraseñas se guardan usando BCrypt, nunca en texto plano.
 *
 * Cuentas:
 * admin / Admin123   (ADMIN)
 * luis  / Tecnico123 (TECNICO, técnico con ID 1)
 * diana / Tecnico123 (TECNICO, técnico con ID 2)
 */
@Component
public class InicializadorUsuarios implements CommandLineRunner {

    private final IUsuarioRepository usuarioRepository;
    private final ITecnicoRepository tecnicoRepository;
    private final PasswordEncoder passwordEncoder;

    public InicializadorUsuarios(IUsuarioRepository usuarioRepository,
                                 ITecnicoRepository tecnicoRepository,
                                 PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("admin", "Admin123", "ADMIN", null);

        if (tecnicoRepository.existsById(1)) {
            crearSiNoExiste("luis", "Tecnico123", "TECNICO", 1);
        } else {
            System.out.println(">>> No se creó el usuario luis: no existe el técnico con ID 1.");
        }

        if (tecnicoRepository.existsById(2)) {
            crearSiNoExiste("diana", "Tecnico123", "TECNICO", 2);
        } else {
            System.out.println(">>> No se creó el usuario diana: no existe el técnico con ID 2.");
        }
    }

    private void crearSiNoExiste(String username, String clave, String rol, Integer idTecnico) {
        if (usuarioRepository.existsByUsername(username)) {
            return;
        }

        UsuarioModel usuario = new UsuarioModel();
        usuario.setUsername(username);
        usuario.setPasswordHash(passwordEncoder.encode(clave));
        usuario.setRol(rol);
        usuario.setIdTecnico(idTecnico);
        usuario.setActivo(true);
        usuarioRepository.save(usuario);

        System.out.println(">>> Cuenta inicial creada: " + username + " (" + rol + ")");
    }
}
