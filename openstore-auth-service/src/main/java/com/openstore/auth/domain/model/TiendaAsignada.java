package com.openstore.auth.domain.model;

/** Tienda en la que trabaja el usuario y el rol que tiene en ella (un usuario puede estar en varias tiendas). */
public record TiendaAsignada(Long tiendaId, String codigo, String nombre, String rol, boolean predeterminada) {
}
