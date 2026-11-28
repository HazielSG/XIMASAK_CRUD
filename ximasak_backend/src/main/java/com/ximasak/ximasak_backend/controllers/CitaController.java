package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.models.CitaModel;
import com.ximasak.ximasak_backend.services.CitaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "http://localhost:4200")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    public List<CitaModel> listar(@AuthenticationPrincipal Jwt jwt) {
        return soloMias(citaService.listar(), jwt);
    }

    @GetMapping("/estado/{estado}")
    public List<CitaModel> listarPorEstado(@PathVariable String estado, @AuthenticationPrincipal Jwt jwt) {
        return soloMias(citaService.listarPorEstado(estado), jwt);
    }

    @GetMapping("/fecha")
    public List<CitaModel> listarPorFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @AuthenticationPrincipal Jwt jwt) {
        return soloMias(citaService.listarPorFecha(fecha), jwt);
    }

    @GetMapping("/{id}")
    public CitaModel buscar(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
        verificarPropiedad(id, jwt);
        return citaService.buscar(id);
    }

    @PostMapping
    public ResponseEntity<CitaModel> registrar(@Valid @RequestBody CitaModel cita, @AuthenticationPrincipal Jwt jwt) {
        if (esTecnico(jwt)) {
            cita.setIdTecnico(idTecnico(jwt)); // un tecnico solo agenda citas para si mismo
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(citaService.registrar(cita));
    }

    @PutMapping("/{id}")
    public CitaModel actualizar(@PathVariable Integer id, @Valid @RequestBody CitaModel cita,
                                @AuthenticationPrincipal Jwt jwt) {
        verificarPropiedad(id, jwt);
        if (esTecnico(jwt)) {
            cita.setIdTecnico(idTecnico(jwt));
        }
        return citaService.actualizar(id, cita);
    }

    @PatchMapping("/{id}/estado")
    public CitaModel cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, String> cuerpo,
                                   @AuthenticationPrincipal Jwt jwt) {
        verificarPropiedad(id, jwt);
        return citaService.cambiarEstado(id, cuerpo.get("estado"));
    }

    // DELETE: solo ADMIN (se controla en SecurityConfig)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        citaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Restriccion por rol ----

    private boolean esTecnico(Jwt jwt) {
        return jwt != null && "TECNICO".equals(jwt.getClaimAsString("rol"));
    }

    private Integer idTecnico(Jwt jwt) {
        Number n = jwt.getClaim("idTecnico");
        return n == null ? null : n.intValue();
    }

    private List<CitaModel> soloMias(List<CitaModel> citas, Jwt jwt) {
        if (!esTecnico(jwt)) {
            return citas;
        }
        Integer mio = idTecnico(jwt);
        return citas.stream().filter(c -> mio != null && mio.equals(c.getIdTecnico())).toList();
    }

    private void verificarPropiedad(Integer id, Jwt jwt) {
        if (!esTecnico(jwt)) {
            return;
        }
        CitaModel cita = citaService.buscar(id);
        if (!Objects.equals(cita.getIdTecnico(), idTecnico(jwt))) {
            throw new RecursoNoEncontradoException("No existe la cita con id " + id);
        }
    }
}