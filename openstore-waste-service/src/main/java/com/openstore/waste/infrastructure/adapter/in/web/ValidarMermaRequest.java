package com.openstore.waste.infrastructure.adapter.in.web;

import jakarta.validation.constraints.Size;

/** Cuerpo opcional de PATCH /api/waste/mermas/{id}/validar. */
public record ValidarMermaRequest(@Size(max = 250) String comentario) {
}
