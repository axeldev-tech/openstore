
package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudReposicionJpaRepository
        extends JpaRepository<SolicitudReposicionEntity, Long> {

    @EntityGraph(attributePaths = "detalles")
    Optional<SolicitudReposicionEntity>
    findFirstByTiendaIdAndEstadoOrderByFechaCreacionDesc(
            Long tiendaId, String estado);

    @EntityGraph(attributePaths = "detalles")
    Optional<SolicitudReposicionEntity>
    findByIdAndTiendaId(Long id, Long tiendaId);

    @EntityGraph(attributePaths = "detalles")
    List<SolicitudReposicionEntity>
    findAllByTiendaIdOrderByFechaCreacionDesc(Long tiendaId);
}
