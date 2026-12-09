package com.openstore.auth.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.openstore.auth.application.port.out.UsuarioRepositoryPort;
import com.openstore.auth.domain.model.TiendaAsignada;
import com.openstore.auth.domain.model.UsuarioAcceso;

@Repository
public class UsuarioJdbcAdapter implements UsuarioRepositoryPort {

    private final JdbcClient jdbc;

    public UsuarioJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<UsuarioAcceso> buscarPorUsername(String username) {
        record Fila(Long id, String username, String passwordHash, boolean activo) {
        }
        Optional<Fila> fila = jdbc.sql("SELECT id, username, password_hash, activo FROM usuario WHERE username = :username")
                .param("username", username)
                .query((rs, n) -> new Fila(rs.getLong("id"), rs.getString("username"),
                        rs.getString("password_hash"), rs.getBoolean("activo")))
                .optional();

        return fila.map(f -> new UsuarioAcceso(f.id(), f.username(), f.passwordHash(), f.activo(), tiendasDe(f.id())));
    }

    private List<TiendaAsignada> tiendasDe(Long usuarioId) {
        return jdbc.sql("""
                        SELECT t.id, t.codigo, t.nombre, r.codigo AS rol, ut.predeterminada
                        FROM usuario_tienda ut
                        JOIN tienda t ON t.id = ut.tienda_id
                        JOIN rol r ON r.id = ut.rol_id
                        WHERE ut.usuario_id = :usuarioId AND ut.activo AND t.activo
                        ORDER BY t.codigo
                        """)
                .param("usuarioId", usuarioId)
                .query((rs, n) -> new TiendaAsignada(rs.getLong("id"), rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("rol"), rs.getBoolean("predeterminada")))
                .list();
    }
}
