package com.openstore.auth.domain.model;

import java.util.List;
import java.util.Optional;

/** Datos de acceso de un usuario: credenciales y tiendas asignadas con su rol. */
public record UsuarioAcceso(Long usuarioId, String username, String passwordHash, boolean activo,
                            List<TiendaAsignada> tiendas) {

    public UsuarioAcceso {
        tiendas = List.copyOf(tiendas);
    }

    /**
     * Elige la tienda activa: la solicitada si la tiene asignada; si no se solicita, la predeterminada
     * o, en su defecto, la primera.
     */
    public Optional<TiendaAsignada> elegirTienda(Long tiendaSolicitada) {
        if (tiendaSolicitada != null) {
            return tiendas.stream().filter(t -> t.tiendaId().equals(tiendaSolicitada)).findFirst();
        }
        return tiendas.stream().filter(TiendaAsignada::predeterminada).findFirst()
                .or(() -> tiendas.stream().findFirst());
    }
}
