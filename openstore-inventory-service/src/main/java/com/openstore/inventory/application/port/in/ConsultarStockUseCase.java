package com.openstore.inventory.application.port.in;

import java.math.BigDecimal;
import java.util.List;

/** Stock actual de la tienda del usuario. Lo usa la bandeja de mermas para mostrar el efecto de aprobar (HU05). */
public interface ConsultarStockUseCase {

    /** @param productoIds vacío o null para todo el stock de la tienda */
    List<StockActual> consultar(Long tiendaId, List<Long> productoIds);

    record StockActual(Long productoId, BigDecimal cantidad) {
    }
}
