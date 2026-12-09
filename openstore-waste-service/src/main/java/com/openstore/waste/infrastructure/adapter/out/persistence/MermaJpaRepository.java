package com.openstore.waste.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MermaJpaRepository extends JpaRepository<MermaEntity, Long> {

    @Query(value = "SELECT nextval('merma_codigo_seq')", nativeQuery = true)
    Long siguienteSecuencia();
}
