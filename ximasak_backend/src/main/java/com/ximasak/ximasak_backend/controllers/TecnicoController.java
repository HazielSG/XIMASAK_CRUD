package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.models.TecnicoModel;
import com.ximasak.ximasak_backend.services.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tecnicos")
@CrossOrigin(origins = "http://localhost:4200")
public class TecnicoController {

    private final TecnicoService tecnicoService;

    public TecnicoController(TecnicoService tecnicoService) {
        this.tecnicoService = tecnicoService;
    }

    @GetMapping
    public List<TecnicoModel> listar() {
        return tecnicoService.listar();
    }

    @GetMapping("/activos")
    public List<TecnicoModel> listarActivos() {
        return tecnicoService.listarActivos();
    }

    @GetMapping("/{id}")
    public TecnicoModel buscar(@PathVariable Integer id) {
        return tecnicoService.buscar(id);
    }

    @PostMapping
    public ResponseEntity<TecnicoModel> registrar(@Valid @RequestBody TecnicoModel tecnico) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tecnicoService.registrar(tecnico));
    }

    @PutMapping("/{id}")
    public TecnicoModel actualizar(@PathVariable Integer id, @Valid @RequestBody TecnicoModel tecnico) {
        return tecnicoService.actualizar(id, tecnico);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        tecnicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
