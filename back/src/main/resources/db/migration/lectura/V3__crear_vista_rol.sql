-- Vista de lectura de roles (se alimentará por proyección desde la base de escritura).
CREATE TABLE autorizacion.vista_rol (
    id             UUID          PRIMARY KEY,
    actualizado_en TIMESTAMPTZ   NOT NULL,
    nombre         VARCHAR(50)   NOT NULL,
    descripcion    VARCHAR(255)  NOT NULL
);
