package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.time.Clock;
import java.time.Year;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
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
        return merma.getId() == null ? insertar(merma) : actualizar(merma);
    }

    private Merma insertar(Merma merma) {
        MermaEntity entity = new MermaEntity(merma.getCodigo(), merma.getTiendaId(), merma.getDivisionId(),
                merma.getEstado().name(), merma.costoTotal(), merma.getRegistradoPor(), merma.getFechaRegistro());
        merma.getLineas().forEach(l -> entity.agregarDetalle(new MermaDetalleEntity(l.productoId(), l.sku(),
                l.descripcion(), l.motivoId(), l.cantidad(), l.unidadMedida(), l.costoUnitario(), l.lote(), l.observacion())));

        MermaEntity guardada = mermas.save(entity);
        guardarHistorial(guardada.getId(), merma.cambiosPendientes());
        merma.asignarId(guardada.getId());
        return merma;
    }

    /**
     * HU04/HU05: aplica las transiciones pendientes. La entidad está gestionada por JPA dentro de la transacción
     * del caso de uso; si otra petición cambió la misma merma en paralelo, @Version lo detecta al confirmar (409).
     */
    private Merma actualizar(Merma merma) {
        MermaEntity entity = mermas.findById(merma.getId())
                .orElseThrow(() -> new MermaNoEncontradaException(merma.getId()));
        for (CambioEstado cambio : merma.cambiosPendientes()) {
            entity.registrarTransicion(cambio.estadoNuevo().name(), cambio.usuarioId(), cambio.comentario(),
                    cambio.fecha());
        }
        mermas.save(entity);
        guardarHistorial(entity.getId(), merma.cambiosPendientes());
        merma.confirmarCambios();
        return merma;
    }

    private void guardarHistorial(Long mermaId, List<CambioEstado> cambios) {
        for (CambioEstado cambio : cambios) {
            historial.save(new MermaHistorialEntity(mermaId,
                    cambio.estadoAnterior() == null ? null : cambio.estadoAnterior().name(),
                    cambio.estadoNuevo().name(), cambio.usuarioId(), cambio.comentario(), cambio.fecha()));
        }
    }

    @Override
    public String siguienteCodigo() {
        return "MER-%d-%06d".formatted(Year.now(clock).getValue(), mermas.siguienteSecuencia());
    }

    @Override
    public Optional<Merma> buscarPorId(Long id) {
        return mermas.findById(id).map(this::aDominio);
    }

    @Override
    public List<Merma> buscarPorTienda(Long tiendaId, EstadoMerma estado) {
        List<MermaEntity> encontradas = estado == null
                ? mermas.findByTiendaIdOrderByFechaRegistroDescIdDesc(tiendaId)
                : mermas.findByTiendaIdAndEstadoOrderByFechaRegistroDescIdDesc(tiendaId, estado.name());
        return encontradas.stream().map(this::aDominio).toList();
    }

    private Merma aDominio(MermaEntity e) {
        return Merma.reconstituir(e.getId(), e.getCodigo(), e.getTiendaId(), e.getDivisionId(),
                EstadoMerma.valueOf(e.getEstado()),
                e.getDetalles().stream().map(d -> new LineaMerma(d.getProductoId(), d.getSku(), d.getDescripcion(),
                        d.getMotivoId(), d.getCantidad(), d.getUnidadMedida(), d.getCostoUnitario(), d.getLote(),
                        d.getObservacion())).toList(),
                e.getRegistradoPor(), e.getFechaRegistro(), e.getVersion());
    }
}
