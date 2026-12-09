package com.openstore.waste.infrastructure.adapter.out.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MermaHistorialJpaRepository extends JpaRepository<MermaHistorialEntity, Long> {

    /** Para HU11: historial en orden cronológico. */
    List<MermaHistorialEntity> findByMermaIdOrderByFechaAscIdAsc(Long mermaId);
}
