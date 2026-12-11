
package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.openstore.commons.error.NotFoundException;
import com.openstore.replenishment.application.port.out.SolicitudReposicionRepositoryPort;
import com.openstore.replenishment.domain.model.SolicitudReposicion;

@Component
public class SolicitudReposicionPersistenceAdapter
        implements SolicitudReposicionRepositoryPort {

    private final SolicitudReposicionJpaRepository repository;

    public SolicitudReposicionPersistenceAdapter(
            SolicitudReposicionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<SolicitudReposicion> buscarSugeridaAbierta(
            Long tiendaId) {

        return repository
                .findFirstByTiendaIdAndEstadoOrderByFechaCreacionDesc(
                        tiendaId, "SUGERIDA")
                .map(this::convertirADominio);
    }

    @Override
    public Optional<SolicitudReposicion> buscarPorIdYTienda(
            Long solicitudId, Long tiendaId) {

        return repository.findByIdAndTiendaId(solicitudId, tiendaId)
                .map(this::convertirADominio);
    }

    @Override
    public List<SolicitudReposicion> listarPorTienda(Long tiendaId) {

        return repository
                .findAllByTiendaIdOrderByFechaCreacionDesc(tiendaId)
                .stream()
                .map(this::convertirADominio)
                .toList();
    }

    @Override
    public SolicitudReposicion guardar(SolicitudReposicion solicitud) {

        SolicitudReposicionEntity entity;

        if (solicitud.id() == null) {
            entity = new SolicitudReposicionEntity();
        } else {
            entity = repository.findById(solicitud.id())
                    .orElseThrow(() -> new NotFoundException(
                            "SOLICITUD_NO_ENCONTRADA",
                            "No existe la solicitud"));
        }

        entity.actualizar(solicitud);

        return convertirADominio(repository.save(entity));
    }

    private SolicitudReposicion convertirADominio(
            SolicitudReposicionEntity entity) {

        var detalles = entity.getDetalles().stream()
                .map(d -> new SolicitudReposicion.Detalle(
                        d.getId(),
                        d.getProductoId(),
                        d.getCantidadSugerida(),
                        d.getCantidadAprobada(),
                        d.getCantidadRecibida()))
                .toList();

        return new SolicitudReposicion(
                entity.getId(),
                entity.getTiendaId(),
                entity.getEstado(),
                entity.getOrigen(),
                entity.getCreadoPor(),
                entity.getFechaCreacion(),
                entity.getGestionadoPor(),
                entity.getFechaGestion(),
                entity.getMotivoAnulacion(),
                detalles
        );
    }
}
