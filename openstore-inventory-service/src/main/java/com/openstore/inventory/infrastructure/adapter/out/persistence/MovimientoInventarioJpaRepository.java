package com.openstore.inventory.infrastructure.adapter.out.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoInventarioJpaRepository extends JpaRepository<MovimientoInventarioEntity, Long> {

    boolean existsByReferenciaAndProductoId(String referencia, Long productoId);

    List<MovimientoInventarioEntity> findByReferenciaOrderById(String referencia);
}
