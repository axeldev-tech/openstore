package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.openstore.waste.application.port.out.MermaHistorialPort;
import com.openstore.waste.domain.model.CambioEstado;
import com.openstore.waste.domain.model.EstadoMerma;

/** Adaptador de salida: lee merma_historial y lo traduce al modelo de dominio. */
@Component
public class MermaHistorialPersistenceAdapter implements MermaHistorialPort {

    private final MermaHistorialJpaRepository historial;

    public MermaHistorialPersistenceAdapter(MermaHistorialJpaRepository historial) {
        this.historial = historial;
    }

    @Override
    public List<CambioEstado> consultar(Long mermaId) {
        return historial.findByMermaIdOrderByFechaAscIdAsc(mermaId).stream()
                .map(e -> new CambioEstado(
                        e.getEstadoAnterior() == null ? null : EstadoMerma.valueOf(e.getEstadoAnterior()),
                        EstadoMerma.valueOf(e.getEstadoNuevo()),
                        e.getUsuarioId(),
                        e.getComentario(),
                        e.getFecha()))
                .toList();
    }
}
