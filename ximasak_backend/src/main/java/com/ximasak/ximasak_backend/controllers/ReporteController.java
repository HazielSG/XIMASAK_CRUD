package com.ximasak.ximasak_backend.controllers;

import com.ximasak.ximasak_backend.models.ProductoModel;
import com.ximasak.ximasak_backend.services.ReporteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "http://localhost:4200")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    public Map<String, Object> resumen() {
        return reporteService.resumenGeneral();
    }

    @GetMapping("/stock-bajo")
    public List<ProductoModel> stockBajo() {
        return reporteService.stockBajo();
    }

    @GetMapping("/citas-por-estado")
    public Map<String, Long> citasPorEstado() {
        return reporteService.citasPorEstado();
    }

    @GetMapping("/servicios-por-estado")
    public Map<String, Long> serviciosPorEstado() {
        return reporteService.serviciosPorEstado();
    }
}
