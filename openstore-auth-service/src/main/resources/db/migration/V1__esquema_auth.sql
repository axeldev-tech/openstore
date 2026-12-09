CREATE TABLE usuario (
    id                 BIGSERIAL PRIMARY KEY,
    username           VARCHAR(50)  NOT NULL UNIQUE,
    password_hash      VARCHAR(100) NOT NULL,
    nombres            VARCHAR(120) NOT NULL,
    email              VARCHAR(120) NOT NULL UNIQUE,
    activo             BOOLEAN      NOT NULL DEFAULT TRUE,
    intentos_fallidos  SMALLINT     NOT NULL DEFAULT 0,
    bloqueado_hasta    TIMESTAMP
);

CREATE TABLE tienda (
    id         BIGSERIAL PRIMARY KEY,
    codigo     VARCHAR(10)  NOT NULL UNIQUE,
    nombre     VARCHAR(120) NOT NULL,
    formato    VARCHAR(30)  NOT NULL,
    direccion  VARCHAR(200),
    activo     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE rol (
    id      BIGSERIAL PRIMARY KEY,
    codigo  VARCHAR(30) NOT NULL UNIQUE,
    nombre  VARCHAR(60) NOT NULL
);

CREATE TABLE usuario_tienda (
    usuario_id      BIGINT  NOT NULL REFERENCES usuario (id),
    tienda_id       BIGINT  NOT NULL REFERENCES tienda (id),
    rol_id          BIGINT  NOT NULL REFERENCES rol (id),
    predeterminada  BOOLEAN NOT NULL DEFAULT FALSE,
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (usuario_id, tienda_id)
);

CREATE TABLE opcion_menu (
    id        BIGSERIAL PRIMARY KEY,
    codigo    VARCHAR(40)  NOT NULL UNIQUE,
    nombre    VARCHAR(80)  NOT NULL,
    ruta      VARCHAR(120),
    icono     VARCHAR(40),
    padre_id  BIGINT REFERENCES opcion_menu (id),
    orden     SMALLINT     NOT NULL DEFAULT 0
);

CREATE TABLE rol_opcion (
    rol_id     BIGINT NOT NULL REFERENCES rol (id),
    opcion_id  BIGINT NOT NULL REFERENCES opcion_menu (id),
    PRIMARY KEY (rol_id, opcion_id)
);
