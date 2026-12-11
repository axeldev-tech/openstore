package com.openstore.waste.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.openstore.commons.error.DependencyUnavailableException;
import com.openstore.waste.application.port.in.ConsultarResumenMermasUseCase;
import com.openstore.waste.application.port.out.CatalogoPort;
import com.openstore.waste.application.port.out.MermaResumenPort;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.Merma;

/**
 * Caso de uso HU10 (lado waste). Obtiene las mermas del periodo por el puerto de salida y calcula los KPIs
 * aquí, en Java, para que las reglas queden visibles y se prueben con datos conocidos.
 *
 * <p>Los nombres de los motivos vienen de catalog-service. Si el catálogo no responde, el dashboard igual se
 * entrega y esos motivos se muestran como "Motivo #id".
 */
@Service
public class ConsultarResumenMermasService implements ConsultarResumenMermasUseCase {

    private static final Logger log = LoggerFactory.getLogger(ConsultarResumenMermasService.class);
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final MermaResumenPort mermas;
    private final CatalogoPort catalogo;
    private final Clock clock;

    public ConsultarResumenMermasService(MermaResumenPort mermas, CatalogoPort catalogo, Clock clock) {
        this.mermas = mermas;
        this.catalogo = catalogo;
        this.clock = clock;
    }

    @Override
    public Resumen consultar(Long tiendaId, LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now(clock);
        LocalDate inicio = desde != null ? desde : fin.withDayOfMonth(1);

        List<Merma> delPeriodo = mermas.buscarEnPeriodo(tiendaId, inicio.atStartOfDay(), fin.plusDays(1).atStartOfDay());
        List<Merma> aprobadas = delPeriodo.stream().filter(m -> m.getEstado() == EstadoMerma.APROBADA).toList();

        BigDecimal costoTotal = aprobadas.stream().map(Merma::costoTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Long, BigDecimal> porDivision = aprobadas.stream().collect(Collectors.groupingBy(
                Merma::getDivisionId, Collectors.reducing(BigDecimal.ZERO, Merma::costoTotal, BigDecimal::add)));
        Map<Long, BigDecimal> porMotivo = aprobadas.stream().flatMap(m -> m.getLineas().stream()).collect(
                Collectors.groupingBy(l -> l.motivoId(), Collectors.reducing(BigDecimal.ZERO, l -> l.costo(), BigDecimal::add)));

        Map<Long, String> nombresMotivo = nombresDeMotivos(porDivision.keySet());

        return new Resumen(
                dosDecimales(costoTotal),
                delPeriodo.size(),
                porcentaje(aprobadas.size(), delPeriodo.size()),
                items(porDivision, id -> "División " + id),
                items(porMotivo, id -> nombresMotivo.getOrDefault(id, "Motivo #" + id)));
    }

    private static BigDecimal porcentaje(int parte, int total) {
        if (total == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return BigDecimal.valueOf(parte).multiply(CIEN).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    private static List<Item> items(Map<Long, BigDecimal> costos, java.util.function.Function<Long, String> etiqueta) {
        return costos.entrySet().stream()
                .map(e -> new Item(etiqueta.apply(e.getKey()), dosDecimales(e.getValue())))
                .sorted(Comparator.comparing(Item::costo).reversed().thenComparing(Item::etiqueta))
                .toList();
    }

    private static BigDecimal dosDecimales(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Pide al catálogo los motivos de cada división con mermas aprobadas y arma id → descripción. */
    private Map<Long, String> nombresDeMotivos(Collection<Long> divisionIds) {
        Map<Long, String> nombres = new HashMap<>();
        for (Long divisionId : divisionIds) {
            try {
                catalogo.motivosDeDivision(divisionId).forEach(m -> nombres.put(m.id(), m.descripcion()));
            } catch (DependencyUnavailableException e) {
                log.warn("No se pudieron obtener los motivos de la división {}; se mostrarán por id", divisionId);
            }
        }
        return nombres;
    }
}
