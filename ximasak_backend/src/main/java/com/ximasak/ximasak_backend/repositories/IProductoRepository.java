package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.ProductoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IProductoRepository extends JpaRepository<ProductoModel, Integer> {

    boolean existsByCodigo(String codigo);

    boolean existsByNombreNormalizadoAndMarcaNormalizada(String nombreNormalizado, String marcaNormalizada);

    boolean existsByNombreNormalizadoAndMarcaNormalizadaAndIdProductoNot(
            String nombreNormalizado, String marcaNormalizada, Integer idProducto);

    List<ProductoModel> findByActivoTrue();

    List<ProductoModel> findByIdCategoria(Integer idCategoria);

    List<ProductoModel> findByNombreContaining(String nombre);

    @Query("SELECT p FROM ProductoModel p WHERE p.stockActual <= p.stockMinimo ORDER BY p.stockActual ASC")
    List<ProductoModel> listarStockBajo();
}
