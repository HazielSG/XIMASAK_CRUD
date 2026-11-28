package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.models.MovimientoStockModel;
import com.ximasak.ximasak_backend.services.MovimientoStockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@CrossOrigin(origins = "http://localhost:4200")
public class MovimientoStockController {

    private final MovimientoStockService movimientoService;

    public MovimientoStockController(MovimientoStockService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping
    public List<MovimientoStockModel> listar() {
        return movimientoService.listar();
    }

    @GetMapping("/producto/{idProducto}")
    public List<MovimientoStockModel> listarPorProducto(@PathVariable Integer idProducto) {
        return movimientoService.listarPorProducto(idProducto);
    }

    @GetMapping("/{id}")
    public MovimientoStockModel buscar(@PathVariable Integer id) {
        return movimientoService.buscar(id);
    }

    @PostMapping
    public ResponseEntity<MovimientoStockModel> registrar(@Valid @RequestBody MovimientoStockModel movimiento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.registrar(movimiento));
    }

    @PutMapping("/{id}")
    public MovimientoStockModel actualizar(@PathVariable Integer id,
                                           @Valid @RequestBody MovimientoStockModel movimiento) {
        return movimientoService.actualizar(id, movimiento);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        movimientoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
