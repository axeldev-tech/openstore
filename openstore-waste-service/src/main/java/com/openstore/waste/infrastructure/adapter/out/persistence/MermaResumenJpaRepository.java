package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consultas de solo lectura para el resumen de HU10. Archivo aparte para no chocar con MermaJpaRepository. */
public interface MermaResumenJpaRepository extends JpaRepository<MermaEntity, Long> {

    @EntityGraph(attributePaths = "detalles")
    List<MermaEntity> findByFechaRegistroGreaterThanEqualAndFechaRegistroLessThan(LocalDateTime desde,
                                                                                  LocalDateTime hastaExclusivo);

    @EntityGraph(attributePaths = "detalles")
    List<MermaEntity> findByTiendaIdAndFechaRegistroGreaterThanEqualAndFechaRegistroLessThan(Long tiendaId,
                                                                                             LocalDateTime desde,
                                                                                             LocalDateTime hastaExclusivo);
}
