-- Vehículo de un conductor (agregado Vehiculo del bounded context conductor). Relación 1 a 1 con conductor.
-- Mismo bounded context, por eso aquí sí hay clave foránea.
CREATE TABLE conductor.vehiculo (
    id                                    UUID         PRIMARY KEY,
    version                               BIGINT       NOT NULL,
    creado_en                             TIMESTAMPTZ  NOT NULL,
    actualizado_en                        TIMESTAMPTZ  NOT NULL,
    conductor_id                          UUID         NOT NULL,
    placa                                 VARCHAR(6)   NOT NULL,
    tipo                                  VARCHAR(20)  NOT NULL,
    marca                                 VARCHAR(40)  NOT NULL,
    linea                                 VARCHAR(40)  NOT NULL,
    color                                 VARCHAR(30)  NOT NULL,
    anio_modelo                           INTEGER      NOT NULL,
    capacidad_carga_kg                    INTEGER      NOT NULL,
    vencimiento_soat                      DATE         NOT NULL,
    vencimiento_revision_tecnico_mecanica DATE         NOT NULL,
    CONSTRAINT uk_vehiculo_conductor UNIQUE (conductor_id),
    CONSTRAINT uk_vehiculo_placa UNIQUE (placa),
    CONSTRAINT fk_vehiculo_conductor FOREIGN KEY (conductor_id) REFERENCES conductor.conductor (id),
    CONSTRAINT ck_vehiculo_tipo CHECK (tipo IN ('MOTOCICLETA', 'CARRO', 'CAMIONETA', 'CAMION')),
    CONSTRAINT ck_vehiculo_capacidad_carga CHECK (capacidad_carga_kg > 0)
);
