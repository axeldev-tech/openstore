package com.openstore.waste.infrastructure.adapter.in.web;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.LineaCommand;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.MermaRegistrada;
import com.openstore.waste.application.port.in.RegistrarMermaUseCase.RegistrarMermaCommand;

import jakarta.validation.Valid;

/**
 * Adaptador de entrada REST. Solo traduce HTTP ↔ caso de uso: no contiene reglas de negocio.
 * HU04, HU05 y HU11 agregan aquí sus endpoints (PATCH /{id}/validar, /{id}/aprobar, GET /{id}/historial).
 */
@RestController
@RequestMapping("/api/waste/mermas")
public class MermaController {

    private final RegistrarMermaUseCase registrarMerma;

    public MermaController(RegistrarMermaUseCase registrarMerma) {
        this.registrarMerma = registrarMerma;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OPERADOR', 'SUPERVISOR', 'JEFE')")
    public ResponseEntity<MermaRegistrada> registrar(@Valid @RequestBody RegistrarMermaRequest request) {
        CurrentUser usuario = CurrentUser.get();
        RegistrarMermaCommand command = new RegistrarMermaCommand(
                usuario.tiendaId(),
                request.divisionId(),
                usuario.usuarioId(),
                request.lineas().stream()
                        .map(l -> new LineaCommand(l.ean(), l.sku(), l.motivoId(), l.cantidad(), l.lote(), l.observacion()))
                        .toList());

        MermaRegistrada registrada = registrarMerma.registrar(command);
        return ResponseEntity.created(URI.create("/api/waste/mermas/" + registrada.id())).body(registrada);
    }
}
