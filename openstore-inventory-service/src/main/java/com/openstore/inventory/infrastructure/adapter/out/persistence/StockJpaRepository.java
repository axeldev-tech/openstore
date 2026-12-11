package com.openstore.inventory.infrastructure.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

public interface StockJpaRepository extends JpaRepository<StockEntity, Long> {

    /** SELECT ... FOR UPDATE: dos descuentos del mismo producto se ejecutan uno detrás del otro. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StockEntity> findByTiendaIdAndProductoId(Long tiendaId, Long productoId);

    List<StockEntity> findByTiendaIdOrderByProductoId(Long tiendaId);

    List<StockEntity> findByTiendaIdAndProductoIdInOrderByProductoId(Long tiendaId, Collection<Long> productoIds);
}
