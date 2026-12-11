package com.openstore.replenishment.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
/**
 * Repositorio JPA para los límites de stock.
 */
public interface LimiteStockJpaRepository
        extends JpaRepository<LimiteStockEntity, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO limite_stock (
                tienda_id,
                producto_id,
                stock_minimo,
                stock_maximo
            )
            VALUES (
                :tiendaId,
                :productoId,
                :minimo,
                :maximo
            )
            ON CONFLICT (tienda_id, producto_id)
            DO UPDATE SET
                stock_minimo = EXCLUDED.stock_minimo,
                stock_maximo = EXCLUDED.stock_maximo
            """, nativeQuery = true)
    void upsert(
            @Param("tiendaId") Long tiendaId,
            @Param("productoId") Long productoId,
            @Param("minimo") BigDecimal minimo,
            @Param("maximo") BigDecimal maximo
    );

    Optional<LimiteStockEntity> findByTiendaIdAndProductoId(
            Long tiendaId, Long productoId);
}