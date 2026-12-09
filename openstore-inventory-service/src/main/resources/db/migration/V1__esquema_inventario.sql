CREATE TABLE stock (
    id           BIGSERIAL PRIMARY KEY,
    tienda_id    BIGINT         NOT NULL,
    producto_id  BIGINT         NOT NULL,
    cantidad     NUMERIC(12, 3) NOT NULL,
    version      INT            NOT NULL DEFAULT 0,
    UNIQUE (tienda_id, producto_id)
);

CREATE TABLE movimiento_inventario (
    id                BIGSERIAL PRIMARY KEY,
    tienda_id         BIGINT         NOT NULL,
    producto_id       BIGINT         NOT NULL,
    tipo              VARCHAR(20)    NOT NULL,
    referencia        VARCHAR(60)    NOT NULL,
    cantidad          NUMERIC(12, 3) NOT NULL,
    saldo_resultante  NUMERIC(12, 3) NOT NULL,
    fecha             TIMESTAMP      NOT NULL
);
-- Idempotencia: una misma referencia (p. ej. el código de la merma) no descuenta dos veces el mismo producto
CREATE UNIQUE INDEX uk_movimiento_referencia ON movimiento_inventario (referencia, producto_id);

CREATE TABLE ajuste (
    id              BIGSERIAL PRIMARY KEY,
    tienda_id       BIGINT      NOT NULL,
    division_id     BIGINT      NOT NULL,
    estado          VARCHAR(20) NOT NULL,
    registrado_por  BIGINT      NOT NULL,
    fecha           TIMESTAMP   NOT NULL
);

CREATE TABLE ajuste_detalle (
    id                BIGSERIAL PRIMARY KEY,
    ajuste_id         BIGINT         NOT NULL REFERENCES ajuste (id),
    producto_id       BIGINT         NOT NULL,
    cantidad_sistema  NUMERIC(12, 3) NOT NULL,
    cantidad_fisica   NUMERIC(12, 3) NOT NULL,
    diferencia        NUMERIC(12, 3) NOT NULL,
    estado            VARCHAR(20)    NOT NULL
);
