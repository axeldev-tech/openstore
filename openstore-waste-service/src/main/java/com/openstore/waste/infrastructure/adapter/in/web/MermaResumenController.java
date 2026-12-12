package com.openstore.waste.infrastructure.adapter.in.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.openstore.commons.security.CurrentUser;
import com.openstore.waste.application.port.in.ConsultarResumenMermasUseCase;
import com.openstore.waste.application.port.in.ConsultarResumenMermasUseCase.Resumen;

/** Adaptador de entrada REST de HU10 (lado waste). Solo traduce HTTP ↔ caso de uso. */
@RestController
@RequestMapping("/api/waste/mermas")
public class MermaResumenController {

    private final ConsultarResumenMermasUseCase consultarResumen;

    public MermaResumenController(ConsultarResumenMermasUseCase consultarResumen) {
        this.consultarResumen = consultarResumen;
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasAnyRole('JEFE', 'GERENTE')")
    public Resumen resumen(@RequestParam(required = false) Long tiendaId,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        CurrentUser usuario = CurrentUser.get();
        Long tienda = AlcanceTienda.resolver(usuario.rol(), usuario.tiendaId(), tiendaId);
        return consultarResumen.consultar(tienda, desde, hasta);
    }
}
