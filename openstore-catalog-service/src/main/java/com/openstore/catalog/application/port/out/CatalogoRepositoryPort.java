package com.openstore.catalog.application.port.out;

import java.util.List;
import java.util.Optional;

import com.openstore.catalog.domain.model.Division;
import com.openstore.catalog.domain.model.MotivoMerma;
import com.openstore.catalog.domain.model.Producto;

public interface CatalogoRepositoryPort {

    Optional<Producto> buscarPorEan(String ean);

    Optional<Producto> buscarPorSku(String sku);

    List<Division> listarDivisiones();

    List<MotivoMerma> listarMotivosDeDivision(Long divisionId);
}
