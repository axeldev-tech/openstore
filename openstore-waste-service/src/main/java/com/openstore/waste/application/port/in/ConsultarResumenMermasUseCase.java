package com.openstore.waste.application.port.in;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * HU10 (lado waste-service) – Resumen de mermas que consume el dashboard de indicators-service.
 * Responsables: Alex Tasilla y Angel Esteban.
 *
 * <p>Reglas del resumen (acordadas para el dashboard):
 * <ul>
 *   <li>El periodo filtra por la fecha de registro de la merma; {@code hasta} es inclusivo.
 *       Si no se indica, el periodo es el mes en curso (desde el día 1 hasta hoy).</li>
 *   <li>{@code cantidadMermas} cuenta todas las mermas del periodo, en cualquier estado.</li>
 *   <li>{@code porcentajeAprobadas} = aprobadas / total del periodo × 100.</li>
 *   <li>{@code costoTotal}, {@code costoPorDivision} y {@code costoPorMotivo} suman solo las mermas
 *       APROBADAS, que son las que ya descontaron stock (pérdida real).</li>
 *   <li>{@code tiendaId} nulo significa todas las tiendas (solo lo usa el GERENTE).</li>
 * </ul>
 */
public interface ConsultarResumenMermasUseCase {

    Resumen consultar(Long tiendaId, LocalDate desde, LocalDate hasta);

    record Resumen(BigDecimal costoTotal, long cantidadMermas, BigDecimal porcentajeAprobadas,
                   List<Item> costoPorDivision, List<Item> costoPorMotivo) {
    }

    record Item(String etiqueta, BigDecimal costo) {
    }
}
