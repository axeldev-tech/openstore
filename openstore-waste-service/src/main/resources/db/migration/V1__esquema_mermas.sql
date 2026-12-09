CREATE SEQUENCE merma_codigo_seq START 1;

CREATE TABLE merma (
    id                BIGSERIAL PRIMARY KEY,
    codigo            VARCHAR(30)    NOT NULL UNIQUE,
    tienda_id         BIGINT         NOT NULL,
    division_id       BIGINT         NOT NULL,
    estado            VARCHAR(20)    NOT NULL,
    costo_total       NUMERIC(14, 4) NOT NULL,
    registrado_por    BIGINT         NOT NULL,
    fecha_registro    TIMESTAMP      NOT NULL,
    validado_por      BIGINT,
    fecha_validacion  TIMESTAMP,
    aprobado_por      BIGINT,
    fecha_aprobacion  TIMESTAMP,
    motivo_rechazo    VARCHAR(250),
    version           INT            NOT NULL DEFAULT 0
);
CREATE INDEX idx_merma_tienda_estado ON merma (tienda_id, estado);

CREATE TABLE merma_detalle (
    id              BIGSERIAL PRIMARY KEY,
    merma_id        BIGINT         NOT NULL REFERENCES merma (id),
    producto_id     BIGINT         NOT NULL,
    sku             VARCHAR(20)    NOT NULL,
    descripcion     VARCHAR(150)   NOT NULL,
    motivo_id       BIGINT         NOT NULL,
    cantidad        NUMERIC(12, 3) NOT NULL,
    unidad_medida   VARCHAR(5)     NOT NULL,
    costo_unitario  NUMERIC(12, 4) NOT NULL,
    lote            VARCHAR(30),
    observacion     VARCHAR(250)
);

CREATE TABLE merma_historial (
    id               BIGSERIAL PRIMARY KEY,
    merma_id         BIGINT       NOT NULL REFERENCES merma (id),
    estado_anterior  VARCHAR(20),
    estado_nuevo     VARCHAR(20)  NOT NULL,
    usuario_id       BIGINT       NOT NULL,
    comentario       VARCHAR(250),
    fecha            TIMESTAMP    NOT NULL
);
CREATE INDEX idx_merma_historial_merma ON merma_historial (merma_id, fecha);
