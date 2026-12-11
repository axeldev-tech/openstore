package com.openstore.inventory.application.port.out;

import com.openstore.inventory.domain.model.MovimientoInventario;

public interface MovimientoRepositoryPort {

    boolean existe(String referencia, Long productoId);

    void guardar(MovimientoInventario movimiento);
}
