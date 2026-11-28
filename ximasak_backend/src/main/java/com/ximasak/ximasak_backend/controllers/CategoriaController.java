package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.models.CategoriaModel;
import com.ximasak.ximasak_backend.services.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "http://localhost:4200")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<CategoriaModel> listar() {
        return categoriaService.listar();
    }

    @GetMapping("/activas")
    public List<CategoriaModel> listarActivas() {
        return categoriaService.listarActivas();
    }

    @GetMapping("/{id}")
    public CategoriaModel buscar(@PathVariable Integer id) {
        return categoriaService.buscar(id);
    }

    @PostMapping
    public ResponseEntity<CategoriaModel> registrar(@Valid @RequestBody CategoriaModel categoria) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.registrar(categoria));
    }

    @PutMapping("/{id}")
    public CategoriaModel actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaModel categoria) {
        return categoriaService.actualizar(id, categoria);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
