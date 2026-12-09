package com.openstore.waste.application.port.out;

import java.math.BigDecimal;
import java.util.List;

/** Puerto hacia catalog-service. La implementación REST está en infrastructure/adapter/out/rest. */
public interface CatalogoPort {

    /** Busca por EAN o, si viene vacío, por SKU. Lanza ProductoNoEncontradoException si no existe. */
    ProductoInfo buscarProducto(String ean, String sku);

    List<MotivoInfo> motivosDeDivision(Long divisionId);

    record ProductoInfo(Long id, String sku, String descripcion, String unidadMedida, boolean admiteDecimales,
                        BigDecimal costoUnitario) {
    }

    record MotivoInfo(Long id, String codigo, String descripcion, boolean requiereLote) {
    }
}
