-- Vehículo de un conductor (agregado Vehiculo del bounded context conductor). Relación 1 a 1 con conductor.
-- Mismo bounded context, por eso aquí sí hay clave foránea.
-- Documentación del vehículo en Argentina: patente (dominio), seguro obligatorio de responsabilidad civil
-- (Ley 24.449, art. 68), VTV o RTO y cédula de identificación del vehículo.
CREATE TABLE conductor.vehiculo (
    id                           UUID         PRIMARY KEY,
    version                      BIGINT       NOT NULL,
    creado_en                    TIMESTAMPTZ  NOT NULL,
    actualizado_en               TIMESTAMPTZ  NOT NULL,
    conductor_id                 UUID         NOT NULL,
    patente                      VARCHAR(7)   NOT NULL,
    tipo                         VARCHAR(20)  NOT NULL,
    marca                        VARCHAR(40)  NOT NULL,
    linea                        VARCHAR(40)  NOT NULL,
    color                        VARCHAR(30)  NOT NULL,
    anio_modelo                  INTEGER      NOT NULL,
    capacidad_carga_kg           INTEGER      NOT NULL,
    aseguradora                  VARCHAR(80)  NOT NULL,
    numero_poliza_seguro         VARCHAR(30)  NOT NULL,
    vencimiento_seguro           DATE         NOT NULL,
    tipo_revision_tecnica        VARCHAR(3)   NOT NULL,
    vencimiento_revision_tecnica DATE         NOT NULL,
    numero_cedula                VARCHAR(12)  NOT NULL,
    conductor_es_titular         BOOLEAN      NOT NULL,
    CONSTRAINT uk_vehiculo_conductor UNIQUE (conductor_id),
    CONSTRAINT uk_vehiculo_patente UNIQUE (patente),
    CONSTRAINT fk_vehiculo_conductor FOREIGN KEY (conductor_id) REFERENCES conductor.conductor (id),
    CONSTRAINT ck_vehiculo_tipo CHECK (tipo IN ('MOTOCICLETA', 'AUTO', 'CAMIONETA', 'CAMION')),
    CONSTRAINT ck_vehiculo_capacidad_carga CHECK (capacidad_carga_kg > 0),
    CONSTRAINT ck_vehiculo_patente
        CHECK (patente ~ '^([A-Z]{3}[0-9]{3}|[A-Z]{2}[0-9]{3}[A-Z]{2}|[0-9]{3}[A-Z]{3}|[A-Z][0-9]{3}[A-Z]{3})$'),
    CONSTRAINT ck_vehiculo_tipo_revision_tecnica CHECK (tipo_revision_tecnica IN ('VTV', 'RTO'))
);
