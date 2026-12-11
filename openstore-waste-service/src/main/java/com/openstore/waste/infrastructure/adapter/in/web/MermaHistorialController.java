package com.openstore.waste.infrastructure.adapter.in.web;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.waste.application.port.in.ConsultarHistorialMermaUseCase;
import com.openstore.waste.application.port.in.ConsultarHistorialMermaUseCase.EventoHistorial;

/** Adaptador de entrada REST de HU11. Solo traduce HTTP ↔ caso de uso: no contiene reglas de negocio. */
@RestController
@RequestMapping("/api/waste/mermas")
public class MermaHistorialController {

    private final ConsultarHistorialMermaUseCase consultarHistorial;

    public MermaHistorialController(ConsultarHistorialMermaUseCase consultarHistorial) {
        this.consultarHistorial = consultarHistorial;
    }

    @GetMapping("/{id}/historial")
    @PreAuthorize("hasAnyRole('OPERADOR', 'SUPERVISOR', 'JEFE')")
    public List<EventoHistorial> historial(@PathVariable Long id) {
        return consultarHistorial.consultar(id, CurrentUser.get().tiendaId());
    }
}
