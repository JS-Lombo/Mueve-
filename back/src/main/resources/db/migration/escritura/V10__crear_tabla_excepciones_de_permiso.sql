-- Permisos que una cuenta tiene o deja de tener por fuera de sus roles (agregado UsuarioSistema), con su motivo.
-- Permisos efectivos = los de sus roles + los CONCEDIDOS - los REVOCADOS. Como máximo una excepción por permiso.
-- Como en rol_permiso, permiso es un nombre del enum Permiso y no lleva CHECK.
CREATE TABLE autorizacion.usuario_sistema_excepcion_permiso (
    usuario_sistema_id UUID         NOT NULL,
    permiso            VARCHAR(50)  NOT NULL,
    tipo               VARCHAR(10)  NOT NULL,
    motivo             VARCHAR(255) NOT NULL,
    CONSTRAINT pk_usuario_sistema_excepcion_permiso PRIMARY KEY (usuario_sistema_id, permiso),
    CONSTRAINT fk_usuario_sistema_excepcion_permiso_usuario_sistema
        FOREIGN KEY (usuario_sistema_id) REFERENCES autorizacion.usuario_sistema (id) ON DELETE CASCADE,
    CONSTRAINT ck_usuario_sistema_excepcion_permiso_tipo CHECK (tipo IN ('CONCEDIDO', 'REVOCADO'))
);
