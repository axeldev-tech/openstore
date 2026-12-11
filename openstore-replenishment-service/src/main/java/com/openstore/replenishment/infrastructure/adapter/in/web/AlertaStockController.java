package com.openstore.replenishment.infrastructure.adapter.in.web;

import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.replenishment.application.port.in.GenerarSugerenciaUseCase;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/replenishment")
public class AlertaStockController {

    private final GenerarSugerenciaUseCase generarSugerencia;

    public AlertaStockController(
            GenerarSugerenciaUseCase generarSugerencia) {
        this.generarSugerencia = generarSugerencia;
    }

    @PostMapping("/alertas-stock")
    @PreAuthorize("hasAnyRole('OPERADOR', 'SUPERVISOR', 'JEFE')")
    public ResponseEntity<Void> registrarAlerta(
            @Valid @RequestBody AlertaStockRequest request) {

        CurrentUser usuario = CurrentUser.get();

        if (!Objects.equals(usuario.tiendaId(), request.tiendaId())) {
            throw new AccessDeniedException(
                    "La tienda no corresponde al usuario autenticado");
        }

        generarSugerencia.registrarAlerta(
                usuario.tiendaId(),
                request.productoId(),
                request.stockActual()
        );

        return ResponseEntity.noContent().build();
    }
}