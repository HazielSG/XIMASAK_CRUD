package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.models.ServicioTecnicoModel;
import com.ximasak.ximasak_backend.services.ServicioTecnicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
@CrossOrigin(origins = "http://localhost:4200")
public class ServicioTecnicoController {

    private final ServicioTecnicoService servicioService;

    public ServicioTecnicoController(ServicioTecnicoService servicioService) {
        this.servicioService = servicioService;
    }

    @GetMapping
    public List<ServicioTecnicoModel> listar() {
        return servicioService.listar();
    }

    @GetMapping("/estado/{estado}")
    public List<ServicioTecnicoModel> listarPorEstado(@PathVariable String estado) {
        return servicioService.listarPorEstado(estado);
    }

    @GetMapping("/{id}")
    public ServicioTecnicoModel buscar(@PathVariable Integer id) {
        return servicioService.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ServicioTecnicoModel> registrar(@Valid @RequestBody ServicioTecnicoModel servicio) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioService.registrar(servicio));
    }

    @PutMapping("/{id}")
    public ServicioTecnicoModel actualizar(@PathVariable Integer id,
                                           @Valid @RequestBody ServicioTecnicoModel servicio) {
        return servicioService.actualizar(id, servicio);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
