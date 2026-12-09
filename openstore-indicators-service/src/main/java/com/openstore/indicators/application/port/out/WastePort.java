package com.openstore.indicators.application.port.out;

import java.time.LocalDate;

import com.openstore.indicators.application.port.in.ConsultarDashboardMermasUseCase.Dashboard;

/**
 * Puerto hacia waste-service. Contrato: GET /api/waste/mermas/resumen?tiendaId=&desde=&hasta=
 * (lo implementa el responsable de waste junto con Angel; acordar el JSON antes de codificar).
 * TODO(HU10): implementar el adaptador REST con RestClientFactory.
 */
public interface WastePort {

    Dashboard obtenerResumen(Long tiendaId, LocalDate desde, LocalDate hasta);
}
