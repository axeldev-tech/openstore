package com.openstore.indicators.infrastructure.adapter.in.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase;
import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase.Dashboard;

/** Adaptador de entrada REST de HU10. Solo traduce HTTP ↔ caso de uso: no contiene reglas de negocio. */
@RestController
@RequestMapping("/api/indicators/mermas")
public class DashboardMermasController {

    private final ConsultarDashboardMermasUseCase consultarDashboard;

    public DashboardMermasController(ConsultarDashboardMermasUseCase consultarDashboard) {
        this.consultarDashboard = consultarDashboard;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('JEFE', 'GERENTE')")
    public Dashboard dashboard(@RequestParam(required = false) Long tiendaId,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        CurrentUser usuario = CurrentUser.get();
        Long tienda = AlcanceTienda.resolver(usuario.rol(), usuario.tiendaId(), tiendaId);
        return consultarDashboard.consultar(tienda, desde, hasta);
    }
}
