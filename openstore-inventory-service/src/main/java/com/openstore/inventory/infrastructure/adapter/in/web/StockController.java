package com.openstore.inventory.infrastructure.adapter.in.web;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.inventory.application.port.in.ConsultarStockUseCase;
import com.openstore.inventory.application.port.in.ConsultarStockUseCase.StockActual;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.Linea;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.RegistrarMovimientoCommand;
import com.openstore.inventory.application.port.in.RegistrarMovimientoUseCase.ResultadoMovimiento;

import jakarta.validation.Valid;

/**
 * Adaptador de entrada REST de stock. waste-service llama a POST /movimientos reenviando el JWT del usuario,
 * así que el rol y la tienda que se validan aquí son los de quien aprobó la merma.
 */
@RestController
@RequestMapping("/api/inventory/stock")
public class StockController {

    private final RegistrarMovimientoUseCase registrarMovimiento;
    private final ConsultarStockUseCase consultarStock;

    public StockController(RegistrarMovimientoUseCase registrarMovimiento, ConsultarStockUseCase consultarStock) {
        this.registrarMovimiento = registrarMovimiento;
        this.consultarStock = consultarStock;
    }

    @PostMapping("/movimientos")
    @PreAuthorize("hasAnyRole('OPERADOR', 'SUPERVISOR', 'JEFE')")
    public ResultadoMovimiento registrar(@Valid @RequestBody RegistrarMovimientoRequest request) {
        if (!request.tiendaId().equals(CurrentUser.get().tiendaId())) {
            throw new AccessDeniedException("No puede mover stock de otra tienda");
        }
        return registrarMovimiento.registrar(new RegistrarMovimientoCommand(request.tiendaId(), request.tipo(),
                request.referencia(), request.lineas().stream().map(l -> new Linea(l.productoId(), l.cantidad())).toList()));
    }

    /** GET /api/inventory/stock?productoIds=1,4 — stock actual de la tienda del usuario. */
    @GetMapping
    @PreAuthorize("hasAnyRole('OPERADOR', 'SUPERVISOR', 'JEFE', 'GERENTE')")
    public List<StockActual> consultar(@RequestParam(required = false) List<Long> productoIds) {
        return consultarStock.consultar(CurrentUser.get().tiendaId(), productoIds);
    }
}
