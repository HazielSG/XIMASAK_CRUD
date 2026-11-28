package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.models.ClienteModel;
import com.ximasak.ximasak_backend.services.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "http://localhost:4200")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<ClienteModel> listar() {
        return clienteService.listar();
    }

    @GetMapping("/activos")
    public List<ClienteModel> listarActivos() {
        return clienteService.listarActivos();
    }

    @GetMapping("/{id}")
    public ClienteModel buscar(@PathVariable Integer id) {
        return clienteService.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ClienteModel> registrar(@Valid @RequestBody ClienteModel cliente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.registrar(cliente));
    }

    @PutMapping("/{id}")
    public ClienteModel actualizar(@PathVariable Integer id, @Valid @RequestBody ClienteModel cliente) {
        return clienteService.actualizar(id, cliente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
