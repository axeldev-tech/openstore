package com.openstore.indicators.application.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase;
import com.openstore.indicators.application.port.out.WastePort;

/**
 * Caso de uso HU10. Este servicio no tiene base de datos (CA3): los indicadores los calcula waste-service y
 * aquí se piden por el puerto de salida. La regla de qué tienda puede ver cada rol (CA1) la resuelve el
 * controlador antes de llegar aquí, y waste-service la vuelve a aplicar con el JWT reenviado.
 */
@Service
public class ConsultarDashboardMermasService implements ConsultarDashboardMermasUseCase {

    private final WastePort waste;

    public ConsultarDashboardMermasService(WastePort waste) {
        this.waste = waste;
    }

    @Override
    public Dashboard consultar(Long tiendaId, LocalDate desde, LocalDate hasta) {
        return waste.obtenerResumen(tiendaId, desde, hasta);
    }
}
