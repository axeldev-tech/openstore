package com.openstore.catalog.infrastructure.adapter.in.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.catalog.application.port.in.ConsultarCatalogoUseCase;
import com.openstore.catalog.domain.model.Division;
import com.openstore.catalog.domain.model.MotivoMerma;
import com.openstore.catalog.domain.model.Producto;

@RestController
@RequestMapping("/api/catalog")
public class CatalogoController {

    private final ConsultarCatalogoUseCase useCase;

    public CatalogoController(ConsultarCatalogoUseCase useCase) {
        this.useCase = useCase;
    }

    /** GET /api/catalog/productos?ean=7750000000011 o ?sku=100001 */
    @GetMapping("/productos")
    public Producto buscarProducto(@RequestParam(required = false) String ean,
                                   @RequestParam(required = false) String sku) {
        return useCase.buscarProducto(ean, sku);
    }

    @GetMapping("/divisiones")
    public List<Division> listarDivisiones() {
        return useCase.listarDivisiones();
    }

    @GetMapping("/divisiones/{divisionId}/motivos")
    public List<MotivoMerma> listarMotivos(@PathVariable Long divisionId) {
        return useCase.listarMotivosDeDivision(divisionId);
    }
}
