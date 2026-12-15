-- Roles (agregado Rol del bounded context autorizacion) y los permisos que agrupan.
-- El catálogo de permisos es el enum Permiso del código: no lleva CHECK para no exigir una migración
-- cada vez que se agrega un permiso.
CREATE TABLE autorizacion.rol (
    id             UUID          PRIMARY KEY,
    version        BIGINT        NOT NULL,
    creado_en      TIMESTAMPTZ   NOT NULL,
    actualizado_en TIMESTAMPTZ   NOT NULL,
    nombre         VARCHAR(50)   NOT NULL,
    descripcion    VARCHAR(255)  NOT NULL,
    CONSTRAINT uk_rol_nombre UNIQUE (nombre)
);

CREATE TABLE autorizacion.rol_permiso (
    rol_id  UUID         NOT NULL,
    permiso VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_rol_permiso PRIMARY KEY (rol_id, permiso),
    CONSTRAINT fk_rol_permiso_rol FOREIGN KEY (rol_id) REFERENCES autorizacion.rol (id) ON DELETE CASCADE
);
