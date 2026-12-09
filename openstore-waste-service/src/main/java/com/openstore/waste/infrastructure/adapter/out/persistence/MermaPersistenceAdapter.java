package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.time.Clock;
import java.time.Year;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.model.CambioEstado;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

/** Adaptador de salida: traduce entre el agregado Merma y las entidades JPA. */
@Component
public class MermaPersistenceAdapter implements MermaRepositoryPort {

    private final MermaJpaRepository mermas;
    private final MermaHistorialJpaRepository historial;
    private final Clock clock;

    public MermaPersistenceAdapter(MermaJpaRepository mermas, MermaHistorialJpaRepository historial, Clock clock) {
        this.mermas = mermas;
        this.historial = historial;
        this.clock = clock;
    }

    @Override
    public Merma guardar(Merma merma) {
        if (merma.getId() != null) {
            // TODO(HU04/HU05): actualizar estado, validado_por/aprobado_por y fechas de una merma existente.
            throw new UnsupportedOperationException("Actualizar una merma se implementa en HU04/HU05");
        }
        MermaEntity entity = new MermaEntity(merma.getCodigo(), merma.getTiendaId(), merma.getDivisionId(),
                merma.getEstado().name(), merma.costoTotal(), merma.getRegistradoPor(), merma.getFechaRegistro());
        merma.getLineas().forEach(l -> entity.agregarDetalle(new MermaDetalleEntity(l.productoId(), l.sku(),
                l.descripcion(), l.motivoId(), l.cantidad(), l.unidadMedida(), l.costoUnitario(), l.lote(), l.observacion())));

        MermaEntity guardada = mermas.save(entity);
        for (CambioEstado cambio : merma.cambiosPendientes()) {
            historial.save(new MermaHistorialEntity(guardada.getId(),
                    cambio.estadoAnterior() == null ? null : cambio.estadoAnterior().name(),
                    cambio.estadoNuevo().name(), cambio.usuarioId(), cambio.comentario(), cambio.fecha()));
        }
        merma.asignarId(guardada.getId());
        return merma;
    }

    @Override
    public String siguienteCodigo() {
        return "MER-%d-%06d".formatted(Year.now(clock).getValue(), mermas.siguienteSecuencia());
    }

    @Override
    public Optional<Merma> buscarPorId(Long id) {
        return mermas.findById(id).map(e -> Merma.reconstituir(e.getId(), e.getCodigo(), e.getTiendaId(),
                e.getDivisionId(), EstadoMerma.valueOf(e.getEstado()),
                e.getDetalles().stream().map(d -> new LineaMerma(d.getProductoId(), d.getSku(), d.getDescripcion(),
                        d.getMotivoId(), d.getCantidad(), d.getUnidadMedida(), d.getCostoUnitario(), d.getLote(),
                        d.getObservacion())).toList(),
                e.getRegistradoPor(), e.getFechaRegistro(), e.getVersion()));
    }
}
