package com.openstore.catalog.application.port.in;

import java.util.List;

import com.openstore.catalog.domain.model.Division;
import com.openstore.catalog.domain.model.MotivoMerma;
import com.openstore.catalog.domain.model.Producto;

/** Consultas del catálogo que necesita el registro de mermas (HU03). */
public interface ConsultarCatalogoUseCase {

    /** Busca por EAN (lector USB) o, si no viene, por SKU. */
    Producto buscarProducto(String ean, String sku);

    List<Division> listarDivisiones();

    List<MotivoMerma> listarMotivosDeDivision(Long divisionId);
}
