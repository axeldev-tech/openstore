
ALTER TABLE solicitud_reposicion
    ADD COLUMN gestionado_por BIGINT,
    ADD COLUMN fecha_gestion TIMESTAMP,
    ADD COLUMN motivo_anulacion VARCHAR(250);
