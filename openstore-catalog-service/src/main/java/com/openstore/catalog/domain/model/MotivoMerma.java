package com.openstore.catalog.domain.model;

/** Motivo de merma. Si requiereLote es true, la línea de merma debe indicar el lote. */
public record MotivoMerma(Long id, String codigo, String descripcion, boolean requiereLote) {
}
