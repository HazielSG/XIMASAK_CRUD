package com.ximasak.ximasak_backend.services;

import com.ximasak.ximasak_backend.exceptions.RecursoNoEncontradoException;
import com.ximasak.ximasak_backend.exceptions.ReglaNegocioException;
import com.ximasak.ximasak_backend.models.ProductoModel;
import com.ximasak.ximasak_backend.repositories.IMovimientoStockRepository;
import com.ximasak.ximasak_backend.repositories.IProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Locale;

@Service
public class ProductoService {

    private final IProductoRepository productoRepository;
    private final IMovimientoStockRepository movimientoRepository;

    public ProductoService(IProductoRepository productoRepository,
                           IMovimientoStockRepository movimientoRepository) {
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    public List<ProductoModel> listar() {
        return productoRepository.findAll();
    }

    public List<ProductoModel> listarActivos() {
        return productoRepository.findByActivoTrue();
    }

    public List<ProductoModel> listarStockBajo() {
        return productoRepository.listarStockBajo();
    }

    public List<ProductoModel> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContaining(nombre);
    }

    public ProductoModel buscar(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id));
    }

    public ProductoModel registrar(ProductoModel producto) {
        producto.setIdProducto(null);
        normalizarNombreYMarca(producto);
        normalizarCodigo(producto);

        if (productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new ReglaNegocioException("Ya existe un producto con el codigo " + producto.getCodigo());
        }
        validarProductoUnico(producto.getNombreNormalizado(), producto.getMarcaNormalizada(), null);

        if (producto.getActivo() == null) {
            producto.setActivo(Boolean.TRUE);
        }
        try {
            return productoRepository.saveAndFlush(producto);
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("Ya existe un producto con ese código o con el mismo nombre y marca.");
        }
    }

    public ProductoModel actualizar(Integer id, ProductoModel producto) {
        ProductoModel registrado = buscar(id);
        normalizarNombreYMarca(producto);
        normalizarCodigo(producto);

        if (!producto.getCodigo().equalsIgnoreCase(registrado.getCodigo())
                && productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new ReglaNegocioException("Ya existe un producto con el codigo " + producto.getCodigo());
        }
        validarProductoUnico(producto.getNombreNormalizado(), producto.getMarcaNormalizada(), id);

        registrado.setCodigo(producto.getCodigo());
        registrado.setNombre(producto.getNombre());
        registrado.setDescripcion(producto.getDescripcion());
        registrado.setIdCategoria(producto.getIdCategoria());
        registrado.setMarca(producto.getMarca());
        registrado.setPrecioUnitario(producto.getPrecioUnitario());
        registrado.setStockActual(producto.getStockActual());
        registrado.setStockMinimo(producto.getStockMinimo());
        registrado.setActivo(producto.getActivo() == null ? Boolean.TRUE : producto.getActivo());

        try {
            return productoRepository.saveAndFlush(registrado);
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("Ya existe otro producto con ese código o con el mismo nombre y marca.");
        }
    }

    private void normalizarNombreYMarca(ProductoModel producto) {
        String nombre = normalizarEspacios(producto.getNombre());
        String marca = normalizarEspacios(producto.getMarca());

        producto.setNombre(nombre);
        producto.setMarca(marca.isEmpty() ? null : marca);
        producto.setNombreNormalizado(normalizarClave(nombre));
        producto.setMarcaNormalizada(normalizarClave(marca));
    }

    private void normalizarCodigo(ProductoModel producto) {
        if (producto.getCodigo() != null) {
            producto.setCodigo(normalizarEspacios(producto.getCodigo()));
        }
    }

    private String normalizarEspacios(String texto) {
        return texto == null ? "" : texto.replaceAll("(?U)\\s+", " ").trim();
    }

    private String normalizarClave(String texto) {
        return normalizarEspacios(texto).toLowerCase(Locale.ROOT);
    }

    private void validarProductoUnico(String nombreNormalizado, String marcaNormalizada, Integer idIgnorado) {
        if (nombreNormalizado == null || nombreNormalizado.isBlank()) {
            return;
        }

        boolean existe = idIgnorado == null
                ? productoRepository.existsByNombreNormalizadoAndMarcaNormalizada(nombreNormalizado, marcaNormalizada)
                : productoRepository.existsByNombreNormalizadoAndMarcaNormalizadaAndIdProductoNot(
                        nombreNormalizado, marcaNormalizada, idIgnorado);

        if (existe) {
            throw new ReglaNegocioException(
                    "Ya existe un producto con el mismo nombre y marca. Verifica el inventario antes de registrarlo.");
        }
    }

    public void eliminar(Integer id) {
        ProductoModel producto = buscar(id);

        if (!movimientoRepository.findByIdProductoOrderByIdMovimientoDesc(id).isEmpty()) {
            throw new ReglaNegocioException(
                    "No se puede eliminar el producto porque tiene movimientos de stock registrados.");
        }

        productoRepository.delete(producto);
    }
}
