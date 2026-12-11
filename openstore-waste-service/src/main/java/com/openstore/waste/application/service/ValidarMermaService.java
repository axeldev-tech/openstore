package com.openstore.waste.application.service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openstore.waste.application.port.in.ValidarMermaUseCase;
import com.openstore.waste.application.port.out.MermaRepositoryPort;
import com.openstore.waste.domain.exception.MermaNoEncontradaException;
import com.openstore.waste.domain.model.Merma;

/** Caso de uso HU04. El rol (SUPERVISOR) lo exige el controlador; aquí, la tienda y el estado. */
@Service
public class ValidarMermaService implements ValidarMermaUseCase {

    private final MermaRepositoryPort mermas;
    private final Clock clock;

    public ValidarMermaService(MermaRepositoryPort mermas, Clock clock) {
        this.mermas = mermas;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void validar(Long mermaId, Long usuarioId, Long tiendaId, String comentario) {
        Merma merma = obtenerDeTienda(mermaId, tiendaId);
        merma.validar(usuarioId, comentario, LocalDateTime.now(clock));
        mermas.guardar(merma);
    }

    @Override
    @Transactional
    public void rechazar(Long mermaId, Long usuarioId, Long tiendaId, String motivo) {
        Merma merma = obtenerDeTienda(mermaId, tiendaId);
        merma.rechazarEnValidacion(usuarioId, motivo, LocalDateTime.now(clock));
        mermas.guardar(merma);
    }

    /** Una merma de otra tienda responde 404, igual que una inexistente, para no revelar que existe. */
    private Merma obtenerDeTienda(Long mermaId, Long tiendaId) {
        return mermas.buscarPorId(mermaId)
                .filter(m -> m.perteneceA(tiendaId))
                .orElseThrow(() -> new MermaNoEncontradaException(mermaId));
    }
}
