package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MermaJpaRepository extends JpaRepository<MermaEntity, Long> {

    @Query(value = "SELECT nextval('merma_codigo_seq')", nativeQuery = true)
    Long siguienteSecuencia();

    /** Bandeja sin filtro de estado. Trae los detalles en la misma consulta (evita N+1). */
    @EntityGraph(attributePaths = "detalles")
    List<MermaEntity> findByTiendaIdOrderByFechaRegistroDescIdDesc(Long tiendaId);

    @EntityGraph(attributePaths = "detalles")
    List<MermaEntity> findByTiendaIdAndEstadoOrderByFechaRegistroDescIdDesc(Long tiendaId, String estado);
}
