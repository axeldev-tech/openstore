package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.waste.application.port.out.MermaResumenPort;
import com.openstore.waste.domain.model.EstadoMerma;
import com.openstore.waste.domain.model.LineaMerma;
import com.openstore.waste.domain.model.Merma;

/** Adaptador de salida de HU10: lee las mermas del periodo y las traduce al modelo de dominio. */
@Component
public class MermaResumenPersistenceAdapter implements MermaResumenPort {

    private final MermaResumenJpaRepository repositorio;

    public MermaResumenPersistenceAdapter(MermaResumenJpaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Merma> buscarEnPeriodo(Long tiendaId, LocalDateTime desde, LocalDateTime hastaExclusivo) {
        List<MermaEntity> entidades = tiendaId == null
                ? repositorio.findByFechaRegistroGreaterThanEqualAndFechaRegistroLessThan(desde, hastaExclusivo)
                : repositorio.findByTiendaIdAndFechaRegistroGreaterThanEqualAndFechaRegistroLessThan(
                        tiendaId, desde, hastaExclusivo);
        return entidades.stream().map(this::aDominio).toList();
    }

    private Merma aDominio(MermaEntity e) {
        List<LineaMerma> lineas = e.getDetalles().stream()
                .map(d -> new LineaMerma(d.getProductoId(), d.getSku(), d.getDescripcion(), d.getMotivoId(),
                        d.getCantidad(), d.getUnidadMedida(), d.getCostoUnitario(), d.getLote(), d.getObservacion()))
                .toList();
        return Merma.reconstituir(e.getId(), e.getCodigo(), e.getTiendaId(), e.getDivisionId(),
                EstadoMerma.valueOf(e.getEstado()), lineas, e.getRegistradoPor(), e.getFechaRegistro(), e.getVersion());
    }
}
