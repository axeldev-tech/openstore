CREATE TABLE division (
    id      BIGSERIAL PRIMARY KEY,
    codigo  VARCHAR(10)  NOT NULL UNIQUE,
    nombre  VARCHAR(80)  NOT NULL
);

CREATE TABLE categoria (
    id           BIGSERIAL PRIMARY KEY,
    division_id  BIGINT       NOT NULL REFERENCES division (id),
    nombre       VARCHAR(80)  NOT NULL
);

CREATE TABLE unidad_medida (
    id                BIGSERIAL PRIMARY KEY,
    codigo            VARCHAR(5)  NOT NULL UNIQUE,
    descripcion       VARCHAR(40) NOT NULL,
    admite_decimales  BOOLEAN     NOT NULL
);

CREATE TABLE producto (
    id                BIGSERIAL PRIMARY KEY,
    sku               VARCHAR(20)    NOT NULL UNIQUE,
    descripcion       VARCHAR(150)   NOT NULL,
    categoria_id      BIGINT         NOT NULL REFERENCES categoria (id),
    unidad_medida_id  BIGINT         NOT NULL REFERENCES unidad_medida (id),
    costo_unitario    NUMERIC(12, 4) NOT NULL,
    perecible         BOOLEAN        NOT NULL,
    activo            BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE producto_ean (
    ean          VARCHAR(14) PRIMARY KEY,
    producto_id  BIGINT      NOT NULL REFERENCES producto (id),
    principal    BOOLEAN     NOT NULL DEFAULT FALSE
);

CREATE TABLE motivo_merma (
    id             BIGSERIAL PRIMARY KEY,
    codigo         VARCHAR(20) NOT NULL UNIQUE,
    descripcion    VARCHAR(80) NOT NULL,
    requiere_lote  BOOLEAN     NOT NULL DEFAULT FALSE
);

CREATE TABLE division_motivo (
    division_id  BIGINT NOT NULL REFERENCES division (id),
    motivo_id    BIGINT NOT NULL REFERENCES motivo_merma (id),
    PRIMARY KEY (division_id, motivo_id)
);
