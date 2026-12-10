-- Base de datos de LECTURA (lado de consultas). Vistas desnormalizadas alimentadas por proyecciones.
CREATE SCHEMA IF NOT EXISTS autenticacion;
CREATE SCHEMA IF NOT EXISTS autorizacion;
CREATE SCHEMA IF NOT EXISTS cliente;
CREATE SCHEMA IF NOT EXISTS conductor;
CREATE SCHEMA IF NOT EXISTS envios;
CREATE SCHEMA IF NOT EXISTS pagos;

CREATE TABLE autenticacion.vista_usuario (
    id             UUID         PRIMARY KEY,
    actualizado_en TIMESTAMPTZ  NOT NULL,
    nombre         VARCHAR(50)  NOT NULL
);

CREATE TABLE autorizacion.vista_usuario_sistema (
    id             UUID         PRIMARY KEY,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE cliente.vista_cliente (
    id             UUID         PRIMARY KEY,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE conductor.vista_conductor (
    id             UUID         PRIMARY KEY,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE envios.vista_envio (
    id             UUID         PRIMARY KEY,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

CREATE TABLE pagos.vista_pago (
    id             UUID         PRIMARY KEY,
    actualizado_en TIMESTAMPTZ  NOT NULL
);

