-- Cuenta del usuario dentro de la aplicación (agregado UsuarioSistema del bounded context autorizacion).
-- usuario_id referencia a autenticacion.usuario solo por identidad: no hay FK entre bounded contexts
-- para que puedan evolucionar (o separarse) de forma independiente. La relación 1 a 1 la garantiza el UNIQUE.
ALTER TABLE autorizacion.usuario_sistema
    ADD COLUMN usuario_id     UUID         NOT NULL,
    ADD COLUMN estado         VARCHAR(20)  NOT NULL,
    ADD COLUMN motivo_bloqueo VARCHAR(255);

ALTER TABLE autorizacion.usuario_sistema
    ADD CONSTRAINT uk_usuario_sistema_usuario UNIQUE (usuario_id),
    ADD CONSTRAINT ck_usuario_sistema_estado CHECK (estado IN ('ACTIVO', 'DESACTIVADO', 'BLOQUEADO')),
    ADD CONSTRAINT ck_usuario_sistema_motivo_bloqueo CHECK ((estado = 'BLOQUEADO') = (motivo_bloqueo IS NOT NULL));
