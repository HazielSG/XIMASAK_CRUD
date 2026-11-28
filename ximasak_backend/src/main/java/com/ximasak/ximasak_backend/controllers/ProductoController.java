package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.models.ProductoModel;
import com.ximasak.ximasak_backend.services.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:4200")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoModel> listar() {
        return productoService.listar();
    }

    @GetMapping("/activos")
    public List<ProductoModel> listarActivos() {
        return productoService.listarActivos();
    }

    @GetMapping("/stock-bajo")
    public List<ProductoModel> listarStockBajo() {
        return productoService.listarStockBajo();
    }

    @GetMapping("/buscar")
    public List<ProductoModel> buscarPorNombre(@RequestParam String nombre) {
        return productoService.buscarPorNombre(nombre);
    }

    @GetMapping("/{id}")
    public ProductoModel buscar(@PathVariable Integer id) {
        return productoService.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ProductoModel> registrar(@Valid @RequestBody ProductoModel producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.registrar(producto));
    }

    @PutMapping("/{id}")
    public ProductoModel actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoModel producto) {
        return productoService.actualizar(id, producto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
