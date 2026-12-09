package com.openstore.catalog.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.openstore.catalog.application.port.in.ConsultarCatalogoUseCase;
import com.openstore.catalog.application.port.out.CatalogoRepositoryPort;
import com.openstore.catalog.domain.exception.ProductoNoEncontradoException;
import com.openstore.catalog.domain.model.Division;
import com.openstore.catalog.domain.model.MotivoMerma;
import com.openstore.catalog.domain.model.Producto;
import com.openstore.commons.error.BusinessRuleException;

@Service
@Transactional(readOnly = true)
public class ConsultarCatalogoService implements ConsultarCatalogoUseCase {

    private final CatalogoRepositoryPort repository;

    public ConsultarCatalogoService(CatalogoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Producto buscarProducto(String ean, String sku) {
        if (StringUtils.hasText(ean)) {
            return repository.buscarPorEan(ean.trim())
                    .orElseThrow(() -> new ProductoNoEncontradoException("EAN " + ean));
        }
        if (StringUtils.hasText(sku)) {
            return repository.buscarPorSku(sku.trim())
                    .orElseThrow(() -> new ProductoNoEncontradoException("SKU " + sku));
        }
        throw new BusinessRuleException("PARAMETRO_REQUERIDO", "Debe indicar ean o sku");
    }

    @Override
    public List<Division> listarDivisiones() {
        return repository.listarDivisiones();
    }

    @Override
    public List<MotivoMerma> listarMotivosDeDivision(Long divisionId) {
        return repository.listarMotivosDeDivision(divisionId);
    }
}
