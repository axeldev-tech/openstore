CREATE TABLE limite_stock (
    id            BIGSERIAL PRIMARY KEY,
    tienda_id     BIGINT         NOT NULL,
    producto_id   BIGINT         NOT NULL,
    stock_minimo  NUMERIC(12, 3) NOT NULL,
    stock_maximo  NUMERIC(12, 3) NOT NULL,
    UNIQUE (tienda_id, producto_id),
    CHECK (stock_maximo >= stock_minimo)
);

CREATE TABLE solicitud_reposicion (
    id              BIGSERIAL PRIMARY KEY,
    tienda_id       BIGINT      NOT NULL,
    estado          VARCHAR(20) NOT NULL,
    origen          VARCHAR(20) NOT NULL,
    creado_por      BIGINT,
    fecha_creacion  TIMESTAMP   NOT NULL
);

CREATE TABLE reposicion_detalle (
    id                 BIGSERIAL PRIMARY KEY,
    solicitud_id       BIGINT         NOT NULL REFERENCES solicitud_reposicion (id),
    producto_id        BIGINT         NOT NULL,
    cantidad_sugerida  NUMERIC(12, 3) NOT NULL,
    cantidad_aprobada  NUMERIC(12, 3),
    cantidad_recibida  NUMERIC(12, 3)
);
