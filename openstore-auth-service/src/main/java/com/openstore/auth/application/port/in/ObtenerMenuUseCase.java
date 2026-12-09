package com.openstore.auth.application.port.in;

import java.util.List;

/**
 * HU02 – Menú por rol. Responsable: Onil Verano.
 *
 * <p>Criterios de aceptación:
 * <ul>
 *   <li>CA1: el menú se arma con las opciones del rol que el usuario tiene en la tienda activa
 *       (tablas rol, opcion_menu, rol_opcion cargadas con Flyway).</li>
 *   <li>CA2: si cambia de tienda y su rol es distinto, el menú cambia.</li>
 *   <li>CA3: el frontend oculta lo que no corresponde y el backend responde 403 (guard + @PreAuthorize).</li>
 * </ul>
 * Endpoint sugerido: GET /api/auth/menu (usa CurrentUser.get() para el rol y la tienda).
 * TODO(HU02): implementar ObtenerMenuService + adaptador JPA + controlador + tests.
 */
public interface ObtenerMenuUseCase {

    List<OpcionMenu> obtener(Long usuarioId, Long tiendaId);

    record OpcionMenu(String codigo, String nombre, String ruta, String icono, int orden) {
    }
}
