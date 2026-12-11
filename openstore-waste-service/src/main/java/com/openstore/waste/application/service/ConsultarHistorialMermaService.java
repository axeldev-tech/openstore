package com.openstore.waste.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.waste.application.port.in.ConsultarHistorialMermaUseCase;
import com.openstore.waste.application.port.out.MermaHistorialPort;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.model.CambioEstado;

/**
 * Caso de uso HU11. Mismo patrón que HU03:
 * 1) obtener datos por puertos de salida, 2) aplicar las reglas, 3) devolver el resultado.
 *
 * <p>CA2: una merma de otra tienda responde igual que una inexistente (404), para no revelar que existe.
 */
@Service
public class ConsultarHistorialMermaService implements ConsultarHistorialMermaUseCase {

    private final MermaRepositoryPort mermas;
    private final MermaHistorialPort historial;

    public ConsultarHistorialMermaService(MermaRepositoryPort mermas, MermaHistorialPort historial) {
        this.mermas = mermas;
        this.historial = historial;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventoHistorial> consultar(Long mermaId, Long tiendaId) {
        mermas.buscarPorId(mermaId)
                .filter(merma -> merma.perteneceA(tiendaId))
                .orElseThrow(() -> new MermaNoEncontradaException(mermaId));

        return historial.consultar(mermaId).stream().map(this::aEvento).toList();
    }

    private EventoHistorial aEvento(CambioEstado cambio) {
        return new EventoHistorial(
                cambio.estadoAnterior() == null ? null : cambio.estadoAnterior().name(),
                cambio.estadoNuevo().name(),
                cambio.usuarioId(),
                cambio.comentario(),
                cambio.fecha());
    }
}
