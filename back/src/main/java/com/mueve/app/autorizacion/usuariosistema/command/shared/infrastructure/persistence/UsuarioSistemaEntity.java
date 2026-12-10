package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un usuario del sistema con roles y permisos.
 *
 * <p>Solo representa la fila de la tabla {@code autorizacion.usuario_sistema}; el comportamiento pertenece
 * al modelo de dominio {@code UsuarioSistema}, que se traduce a/desde esta entidad en el adaptador de persistencia.
 */
@Getter
@Entity
@Table(name = "usuario_sistema", schema = "autorizacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsuarioSistemaEntity extends EntidadEscrituraBase {

    public UsuarioSistemaEntity(UUID id) {
        super(id);
    }
}
