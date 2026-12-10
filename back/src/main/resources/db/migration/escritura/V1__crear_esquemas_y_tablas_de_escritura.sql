-- Base de datos de ESCRITURA (lado de comandos). Un esquema por bounded context.
CREATE SCHEMA IF NOT EXISTS autenticacion;
CREATE SCHEMA IF NOT EXISTS autorizacion;
CREATE SCHEMA IF NOT EXISTS cliente;
CREATE SCHEMA IF NOT EXISTS conductor;
CREATE SCHEMA IF NOT EXISTS envios;
CREATE SCHEMA IF NOT EXISTS pagos;

CREATE TABLE autenticacion.usuario (
    id             UUID         PRIMARY KEY,
    version        BIGINT       NOT NULL,
    creado_en      TIMESTAMPTZ  NOT NULL,
    actualizado_en TIMESTAMPTZ  NOT NULL,
    nombre         VARCHAR(50)  NOT NULL
);

CREATE TABLE autorizacion.usuario_sistema (
    id             UUID         PRIMARY KEY,
    version        BIGINT       NOT NULL,
    creado_en      TIMESTAMPTZ  NOT NULL,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE cliente.cliente (
    id             UUID         PRIMARY KEY,
    version        BIGINT       NOT NULL,
    creado_en      TIMESTAMPTZ  NOT NULL,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE conductor.conductor (
    id             UUID         PRIMARY KEY,
    version        BIGINT       NOT NULL,
    creado_en      TIMESTAMPTZ  NOT NULL,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE envios.envio (
    id             UUID         PRIMARY KEY,
    version        BIGINT       NOT NULL,
    creado_en      TIMESTAMPTZ  NOT NULL,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE pagos.pago (
    id             UUID         PRIMARY KEY,
    version        BIGINT       NOT NULL,
    creado_en      TIMESTAMPTZ  NOT NULL,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

