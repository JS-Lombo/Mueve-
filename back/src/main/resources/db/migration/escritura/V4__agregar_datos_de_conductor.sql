-- Rol de conductor de una persona (agregado Conductor del bounded context conductor) y su documentación legal
-- en Argentina: DNI, CUIL, Licencia Nacional de Conducir y certificado de antecedentes penales (Registro
-- Nacional de Reincidencia).
-- usuario_id referencia a autenticacion.usuario solo por identidad (sin FK entre bounded contexts).
ALTER TABLE conductor.conductor
    ADD COLUMN usuario_id                       UUID         NOT NULL,
    ADD COLUMN estado                           VARCHAR(30)  NOT NULL,
    ADD COLUMN motivo_suspension                VARCHAR(255),
    ADD COLUMN dni                              VARCHAR(8)   NOT NULL,
    ADD COLUMN cuil                             VARCHAR(11)  NOT NULL,
    ADD COLUMN numero_licencia                  VARCHAR(20)  NOT NULL,
    ADD COLUMN clases_licencia                  VARCHAR(100) NOT NULL,
    ADD COLUMN vencimiento_licencia             DATE         NOT NULL,
    ADD COLUMN numero_certificado_antecedentes  VARCHAR(30)  NOT NULL,
    ADD COLUMN emision_certificado_antecedentes DATE         NOT NULL,
    ADD COLUMN registra_antecedentes            BOOLEAN      NOT NULL;

ALTER TABLE conductor.conductor
    ADD CONSTRAINT uk_conductor_usuario UNIQUE (usuario_id),
    ADD CONSTRAINT uk_conductor_numero_licencia UNIQUE (numero_licencia),
    ADD CONSTRAINT uk_conductor_dni UNIQUE (dni),
    ADD CONSTRAINT uk_conductor_cuil UNIQUE (cuil),
    ADD CONSTRAINT ck_conductor_estado CHECK (estado IN ('PENDIENTE_VERIFICACION', 'HABILITADO', 'SUSPENDIDO')),
    ADD CONSTRAINT ck_conductor_motivo_suspension CHECK ((estado = 'SUSPENDIDO') = (motivo_suspension IS NOT NULL)),
    ADD CONSTRAINT ck_conductor_dni CHECK (dni ~ '^[1-9][0-9]{6,7}$'),
    ADD CONSTRAINT ck_conductor_cuil CHECK (cuil ~ '^(20|23|24|27)[0-9]{9}$');
