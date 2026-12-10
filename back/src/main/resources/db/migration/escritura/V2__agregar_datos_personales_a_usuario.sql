-- Datos personales de la persona usuaria (agregado Usuario del bounded context autenticacion).
ALTER TABLE autenticacion.usuario
    ADD COLUMN apellido           VARCHAR(50)  NOT NULL,
    ADD COLUMN tipo_documento     VARCHAR(30)  NOT NULL,
    ADD COLUMN numero_documento   VARCHAR(20)  NOT NULL,
    ADD COLUMN correo_electronico VARCHAR(254) NOT NULL,
    ADD COLUMN telefono           VARCHAR(16)  NOT NULL,
    ADD COLUMN fecha_nacimiento   DATE         NOT NULL;

ALTER TABLE autenticacion.usuario
    ADD CONSTRAINT uk_usuario_correo_electronico UNIQUE (correo_electronico),
    ADD CONSTRAINT uk_usuario_documento UNIQUE (tipo_documento, numero_documento),
    ADD CONSTRAINT ck_usuario_tipo_documento
        CHECK (tipo_documento IN ('CEDULA_CIUDADANIA', 'CEDULA_EXTRANJERIA', 'TARJETA_IDENTIDAD', 'PASAPORTE'));
