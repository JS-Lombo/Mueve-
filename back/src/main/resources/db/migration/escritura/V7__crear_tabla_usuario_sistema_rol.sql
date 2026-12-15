-- Roles de cada cuenta (agregado UsuarioSistema). Rol y UsuarioSistema están en el mismo bounded
-- context (autorizacion), por eso aquí sí hay claves foráneas. Un rol asignado a alguna cuenta no
-- se puede borrar (sin ON DELETE en fk_usuario_sistema_rol_rol).
CREATE TABLE autorizacion.usuario_sistema_rol (
    usuario_sistema_id UUID NOT NULL,
    rol_id             UUID NOT NULL,
    CONSTRAINT pk_usuario_sistema_rol PRIMARY KEY (usuario_sistema_id, rol_id),
    CONSTRAINT fk_usuario_sistema_rol_usuario_sistema
        FOREIGN KEY (usuario_sistema_id) REFERENCES autorizacion.usuario_sistema (id) ON DELETE CASCADE,
    CONSTRAINT fk_usuario_sistema_rol_rol FOREIGN KEY (rol_id) REFERENCES autorizacion.rol (id)
);

CREATE INDEX ix_usuario_sistema_rol_rol ON autorizacion.usuario_sistema_rol (rol_id);
