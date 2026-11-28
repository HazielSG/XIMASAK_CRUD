package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.models.AuditoriaModel;
import com.ximasak.ximasak_backend.repositories.IAuditoriaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class AuditoriaService {
    private final IAuditoriaRepository repo;
    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");
    public AuditoriaService(IAuditoriaRepository repo){this.repo=repo;}
    public void registrar(String usuario, String rol, String accion, String modulo, String descripcion){
        repo.save(new AuditoriaModel(usuario, rol, accion, modulo, descripcion, LocalDateTime.now(ZONA_PERU)));
    }
    public void registrarSesion(String usuario, String rol, String accion){ registrar(usuario, rol, accion, "Autenticación", accion.equals("LOGIN") ? "Inicio de sesión exitoso" : "Cierre de sesión"); }
    public void registrarAccionActual(String accion, String modulo, String descripcion){
        Authentication auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth instanceof JwtAuthenticationToken jwt){
            String rol=jwt.getToken().getClaimAsString("rol");
            registrar(jwt.getName(), rol == null ? "USUARIO" : rol, accion, modulo, descripcion);
        }
    }
    public List<AuditoriaModel> consultar(String username, boolean admin){
        return admin ? repo.findAllByOrderByFechaHoraDesc() : repo.findByUsernameOrderByFechaHoraDesc(username);
    }
}
