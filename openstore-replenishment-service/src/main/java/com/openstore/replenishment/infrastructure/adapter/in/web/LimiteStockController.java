package com.openstore.replenishment.infrastructure.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.replenishment.application.port.in.DefinirLimitesUseCase;

import jakarta.validation.Valid;

/**
 * Controlador REST para definir límites de stock.
 */
@RestController
@RequestMapping("/api/replenishment/limites")
public class LimiteStockController {

    private final DefinirLimitesUseCase definirLimitesUseCase;

    public LimiteStockController(DefinirLimitesUseCase definirLimitesUseCase) {
        this.definirLimitesUseCase = definirLimitesUseCase;
    }

    @PutMapping
    @PreAuthorize("hasRole('JEFE')")
    public ResponseEntity<Void> definirLimites(
            @Valid @RequestBody LimiteStockRequest request) {

        CurrentUser usuario = CurrentUser.get();

        definirLimitesUseCase.definir(
                usuario.tiendaId(),
                request.productoId(),
                request.minimo(),
                request.maximo()
        );

        return ResponseEntity.noContent().build();
    }
}