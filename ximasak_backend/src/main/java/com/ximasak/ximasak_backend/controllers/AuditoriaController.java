package com.ximasak.ximasak_backend.controllers;
import com.ximasak.ximasak_backend.models.AuditoriaModel;
import com.ximasak.ximasak_backend.services.AuditoriaService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/auditoria")
public class AuditoriaController {
    private final AuditoriaService service;
    public AuditoriaController(AuditoriaService service){this.service=service;}
    @GetMapping public List<AuditoriaModel> listar(){
        Authentication auth=SecurityContextHolder.getContext().getAuthentication();
        if(!(auth instanceof JwtAuthenticationToken jwt)) throw new org.springframework.security.access.AccessDeniedException("No autorizado");
        boolean admin="ADMIN".equals(jwt.getToken().getClaimAsString("rol"));
        return service.consultar(jwt.getName(), admin);
    }
}
