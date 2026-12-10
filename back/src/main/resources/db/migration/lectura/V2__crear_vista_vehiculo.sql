-- Vista de lectura de vehículos (se alimentará por proyección desde la base de escritura).
CREATE TABLE conductor.vista_vehiculo (
    id             UUID         PRIMARY KEY,
    actualizado_en TIMESTAMPTZ  NOT NULL,
    conductor_id   UUID         NOT NULL,
    placa          VARCHAR(6)   NOT NULL,
    tipo           VARCHAR(20)  NOT NULL
);
