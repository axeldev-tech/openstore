package com.openstore.indicators.application.port.in;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * HU10 – Dashboard de mermas. Responsable: Angel Esteban.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: JEFE ve su tienda; GERENTE puede filtrar por tienda.</li>
 *   <li>CA2: KPIs del periodo: costo total, número de mermas, costo por división y por motivo, % aprobadas.</li>
 *   <li>CA3: los datos vienen de waste-service (GET /api/waste/mermas/resumen); este servicio no tiene base de datos.</li>
 * </ul>
 * Endpoint: GET /api/indicators/mermas?desde=&hasta=&tiendaId=.
 * TODO(HU10): implementar el servicio, el adaptador REST (WastePort) y los tests con datos conocidos.
 */
public interface ConsultarDashboardMermasUseCase {

    Dashboard consultar(Long tiendaId, LocalDate desde, LocalDate hasta);

    record Dashboard(BigDecimal costoTotal, long cantidadMermas, BigDecimal porcentajeAprobadas,
                     List<Item> costoPorDivision, List<Item> costoPorMotivo) {
    }

    record Item(String etiqueta, BigDecimal costo) {
    }
}
