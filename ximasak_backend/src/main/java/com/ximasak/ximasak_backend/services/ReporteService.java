package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.models.ProductoModel;
import com.ximasak.ximasak_backend.repositories.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    private final IClienteRepository clienteRepository;
    private final ITecnicoRepository tecnicoRepository;
    private final IProductoRepository productoRepository;
    private final ICitaRepository citaRepository;
    private final IServicioTecnicoRepository servicioRepository;
    private final IMovimientoStockRepository movimientoRepository;

    public ReporteService(IClienteRepository clienteRepository,
                          ITecnicoRepository tecnicoRepository,
                          IProductoRepository productoRepository,
                          ICitaRepository citaRepository,
                          IServicioTecnicoRepository servicioRepository,
                          IMovimientoStockRepository movimientoRepository) {
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.productoRepository = productoRepository;
        this.citaRepository = citaRepository;
        this.servicioRepository = servicioRepository;
        this.movimientoRepository = movimientoRepository;
    }

    public Map<String, Object> resumenGeneral() {
        Map<String, Object> resumen = new LinkedHashMap<>();

        resumen.put("totalClientes", clienteRepository.count());
        resumen.put("totalTecnicos", tecnicoRepository.count());
        resumen.put("totalProductos", productoRepository.count());
        resumen.put("totalCitas", citaRepository.count());
        resumen.put("citasProgramadas", citaRepository.countByEstado("Programada"));
        resumen.put("citasAtendidas", citaRepository.countByEstado("Atendida"));
        resumen.put("citasCanceladas", citaRepository.countByEstado("Cancelada"));
        resumen.put("serviciosPendientes", servicioRepository.countByEstado("Pendiente"));
        resumen.put("serviciosEnProceso", servicioRepository.countByEstado("En proceso"));
        resumen.put("serviciosFinalizados", servicioRepository.countByEstado("Finalizado"));
        resumen.put("totalMovimientos", movimientoRepository.count());
        resumen.put("productosStockBajo", productoRepository.listarStockBajo().size());
        resumen.put("valorInventario", valorInventario());

        return resumen;
    }

    public List<ProductoModel> stockBajo() {
        return productoRepository.listarStockBajo();
    }

    public Map<String, Long> citasPorEstado() {
        Map<String, Long> conteo = new LinkedHashMap<>();
        for (String estado : List.of("Programada", "Reprogramada", "Atendida", "Cancelada")) {
            conteo.put(estado, citaRepository.countByEstado(estado));
        }
        return conteo;
    }

    public Map<String, Long> serviciosPorEstado() {
        Map<String, Long> conteo = new LinkedHashMap<>();
        for (String estado : List.of("Pendiente", "En proceso", "Finalizado", "Entregado", "Cancelado")) {
            conteo.put(estado, servicioRepository.countByEstado(estado));
        }
        return conteo;
    }

    private BigDecimal valorInventario() {
        return productoRepository.findAll().stream()
                .map(producto -> producto.getPrecioUnitario()
                        .multiply(BigDecimal.valueOf(producto.getStockActual())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
