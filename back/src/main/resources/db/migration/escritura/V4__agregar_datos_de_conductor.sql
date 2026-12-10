-- Rol de conductor de una persona (agregado Conductor del bounded context conductor).
-- usuario_id referencia a autenticacion.usuario solo por identidad (sin FK entre bounded contexts).
ALTER TABLE conductor.conductor
    ADD COLUMN usuario_id           UUID         NOT NULL,
    ADD COLUMN estado               VARCHAR(30)  NOT NULL,
    ADD COLUMN motivo_suspension    VARCHAR(255),
    ADD COLUMN numero_licencia      VARCHAR(20)  NOT NULL,
    ADD COLUMN categorias_licencia  VARCHAR(40)  NOT NULL,
    ADD COLUMN vencimiento_licencia DATE         NOT NULL;

ALTER TABLE conductor.conductor
    ADD CONSTRAINT uk_conductor_usuario UNIQUE (usuario_id),
    ADD CONSTRAINT uk_conductor_numero_licencia UNIQUE (numero_licencia),
    ADD CONSTRAINT ck_conductor_estado CHECK (estado IN ('PENDIENTE_VERIFICACION', 'HABILITADO', 'SUSPENDIDO')),
    ADD CONSTRAINT ck_conductor_motivo_suspension CHECK ((estado = 'SUSPENDIDO') = (motivo_suspension IS NOT NULL));
