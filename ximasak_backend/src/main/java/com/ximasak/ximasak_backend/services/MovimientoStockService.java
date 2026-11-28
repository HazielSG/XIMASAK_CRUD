package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.MovimientoStockModel;
import com.ximasak.ximasak_backend.models.ProductoModel;
import com.ximasak.ximasak_backend.repositories.IMovimientoStockRepository;
import com.ximasak.ximasak_backend.repositories.IProductoRepository;
import com.ximasak.ximasak_backend.repositories.IServicioTecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovimientoStockService {

    private static final String ENTRADA = "ENTRADA";
    private static final String SALIDA = "SALIDA";

    private final IMovimientoStockRepository movimientoRepository;
    private final IProductoRepository productoRepository;
    private final IServicioTecnicoRepository servicioRepository;

    public MovimientoStockService(IMovimientoStockRepository movimientoRepository,
                                  IProductoRepository productoRepository,
                                  IServicioTecnicoRepository servicioRepository) {
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.servicioRepository = servicioRepository;
    }

    public List<MovimientoStockModel> listar() {
        return movimientoRepository.findAllByOrderByIdMovimientoDesc();
    }

    public List<MovimientoStockModel> listarPorProducto(Integer idProducto) {
        return movimientoRepository.findByIdProductoOrderByIdMovimientoDesc(idProducto);
    }

    public MovimientoStockModel buscar(Integer id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el movimiento con id " + id));
    }

    /**
     * Registra el movimiento y actualiza el stock del producto en la misma transaccion.
     */
    @Transactional
    public MovimientoStockModel registrar(MovimientoStockModel movimiento) {
        movimiento.setIdMovimiento(null);

        ProductoModel producto = productoRepository.findById(movimiento.getIdProducto())
                .orElseThrow(() -> new ReglaNegocioException("El producto seleccionado no existe."));

        if (movimiento.getIdServicio() != null && !servicioRepository.existsById(movimiento.getIdServicio())) {
            throw new ReglaNegocioException("El servicio tecnico seleccionado no existe.");
        }

        int stockResultante = calcularStock(producto.getStockActual(),
                movimiento.getTipoMovimiento(), movimiento.getCantidad());

        producto.setStockActual(stockResultante);
        productoRepository.save(producto);

        return movimientoRepository.save(movimiento);
    }

    /**
     * Al actualizar se revierte el efecto anterior y se aplica el nuevo.
     */
    @Transactional
    public MovimientoStockModel actualizar(Integer id, MovimientoStockModel movimiento) {
        MovimientoStockModel registrado = buscar(id);

        ProductoModel productoAnterior = productoRepository.findById(registrado.getIdProducto())
                .orElseThrow(() -> new ReglaNegocioException("El producto del movimiento no existe."));

        // Revertir el movimiento anterior
        int stockRevertido = calcularStock(productoAnterior.getStockActual(),
                inverso(registrado.getTipoMovimiento()), registrado.getCantidad());
        productoAnterior.setStockActual(stockRevertido);
        productoRepository.save(productoAnterior);

        // Aplicar el nuevo movimiento
        ProductoModel productoNuevo = productoRepository.findById(movimiento.getIdProducto())
                .orElseThrow(() -> new ReglaNegocioException("El producto seleccionado no existe."));

        int stockResultante = calcularStock(productoNuevo.getStockActual(),
                movimiento.getTipoMovimiento(), movimiento.getCantidad());
        productoNuevo.setStockActual(stockResultante);
        productoRepository.save(productoNuevo);

        registrado.setIdProducto(movimiento.getIdProducto());
        registrado.setIdServicio(movimiento.getIdServicio());
        registrado.setTipoMovimiento(movimiento.getTipoMovimiento());
        registrado.setCantidad(movimiento.getCantidad());
        registrado.setMotivo(movimiento.getMotivo());
        registrado.setUsuarioRegistro(movimiento.getUsuarioRegistro());

        return movimientoRepository.save(registrado);
    }

    /**
     * Al eliminar se revierte el efecto del movimiento sobre el stock.
     */
    @Transactional
    public void eliminar(Integer id) {
        MovimientoStockModel movimiento = buscar(id);

        ProductoModel producto = productoRepository.findById(movimiento.getIdProducto())
                .orElseThrow(() -> new ReglaNegocioException("El producto del movimiento no existe."));

        int stockRevertido = calcularStock(producto.getStockActual(),
                inverso(movimiento.getTipoMovimiento()), movimiento.getCantidad());

        producto.setStockActual(stockRevertido);
        productoRepository.save(producto);

        movimientoRepository.delete(movimiento);
    }

    private int calcularStock(int stockActual, String tipoMovimiento, int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que cero.");
        }

        if (ENTRADA.equals(tipoMovimiento)) {
            return stockActual + cantidad;
        }

        if (SALIDA.equals(tipoMovimiento)) {
            if (stockActual < cantidad) {
                throw new ReglaNegocioException(
                        "Stock insuficiente. Disponible: " + stockActual + ", solicitado: " + cantidad + ".");
            }
            return stockActual - cantidad;
        }

        throw new ReglaNegocioException("El tipo de movimiento debe ser ENTRADA o SALIDA.");
    }

    private String inverso(String tipoMovimiento) {
        return ENTRADA.equals(tipoMovimiento) ? SALIDA : ENTRADA;
    }
}
