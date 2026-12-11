
package com.openstore.replenishment.application.port.out;

import java.util.List;
import java.util.Optional;

import com.openstore.replenishment.domain.model.SolicitudReposicion;

public interface SolicitudReposicionRepositoryPort {

    Optional<SolicitudReposicion> buscarSugeridaAbierta(Long tiendaId);

    Optional<SolicitudReposicion> buscarPorIdYTienda(
            Long solicitudId, Long tiendaId);

    List<SolicitudReposicion> listarPorTienda(Long tiendaId);

    SolicitudReposicion guardar(SolicitudReposicion solicitud);
}
