package com.openstore.catalog.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.openstore.catalog.application.port.out.CatalogoRepositoryPort;
import com.openstore.catalog.domain.model.Division;
import com.openstore.catalog.domain.model.MotivoMerma;
import com.openstore.catalog.domain.model.Producto;

/**
 * Adaptador de persistencia de solo lectura. Para datos maestros con joins se usa JdbcClient
 * (más simple que mapear entidades JPA que nadie modifica desde la aplicación).
 */
@Repository
public class CatalogoJdbcAdapter implements CatalogoRepositoryPort {

    private static final String PRODUCTO_SELECT = """
            SELECT p.id, p.sku, p.descripcion, u.codigo AS unidad_medida, u.admite_decimales, p.costo_unitario
            FROM producto p
            JOIN unidad_medida u ON u.id = p.unidad_medida_id
            """;

    private final JdbcClient jdbc;

    public CatalogoJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Producto> buscarPorEan(String ean) {
        return jdbc.sql(PRODUCTO_SELECT + " JOIN producto_ean e ON e.producto_id = p.id WHERE e.ean = :ean AND p.activo")
                .param("ean", ean)
                .query((rs, n) -> new Producto(rs.getLong("id"), rs.getString("sku"), rs.getString("descripcion"),
                        rs.getString("unidad_medida"), rs.getBoolean("admite_decimales"), rs.getBigDecimal("costo_unitario")))
                .optional();
    }

    @Override
    public Optional<Producto> buscarPorSku(String sku) {
        return jdbc.sql(PRODUCTO_SELECT + " WHERE p.sku = :sku AND p.activo")
                .param("sku", sku)
                .query((rs, n) -> new Producto(rs.getLong("id"), rs.getString("sku"), rs.getString("descripcion"),
                        rs.getString("unidad_medida"), rs.getBoolean("admite_decimales"), rs.getBigDecimal("costo_unitario")))
                .optional();
    }

    @Override
    public List<Division> listarDivisiones() {
        return jdbc.sql("SELECT id, codigo, nombre FROM division ORDER BY nombre")
                .query((rs, n) -> new Division(rs.getLong("id"), rs.getString("codigo"), rs.getString("nombre")))
                .list();
    }

    @Override
    public List<MotivoMerma> listarMotivosDeDivision(Long divisionId) {
        return jdbc.sql("""
                        SELECT m.id, m.codigo, m.descripcion, m.requiere_lote
                        FROM motivo_merma m
                        JOIN division_motivo dm ON dm.motivo_id = m.id
                        WHERE dm.division_id = :divisionId
                        ORDER BY m.descripcion
                        """)
                .param("divisionId", divisionId)
                .query((rs, n) -> new MotivoMerma(rs.getLong("id"), rs.getString("codigo"), rs.getString("descripcion"),
                        rs.getBoolean("requiere_lote")))
                .list();
    }
}
