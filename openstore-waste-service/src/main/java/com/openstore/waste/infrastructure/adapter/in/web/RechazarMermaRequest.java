package com.openstore.waste.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo de PATCH /api/waste/mermas/{id}/rechazar. HU04 CA3: sin motivo responde 400. */
public record RechazarMermaRequest(@NotBlank @Size(max = 250) String motivo) {
}
