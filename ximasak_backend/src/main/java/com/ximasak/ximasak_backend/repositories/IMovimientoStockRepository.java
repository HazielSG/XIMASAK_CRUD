package com.ximasak.ximasak_backend.repositories;

import com.ximasak.ximasak_backend.models.MovimientoStockModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IMovimientoStockRepository extends JpaRepository<MovimientoStockModel, Integer> {

    List<MovimientoStockModel> findByIdProductoOrderByIdMovimientoDesc(Integer idProducto);

    List<MovimientoStockModel> findByTipoMovimiento(String tipoMovimiento);

    List<MovimientoStockModel> findAllByOrderByIdMovimientoDesc();
}
