package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

/**
 * Sentido de una {@link ExcepcionDePermiso}: le da a la cuenta un permiso que sus roles no le dan,
 * o le quita uno que sus roles sí le dan.
 */
public enum TipoExcepcionDePermiso {

    /** La cuenta tiene el permiso aunque ninguno de sus roles se lo dé. */
    CONCEDIDO,

    /** La cuenta no tiene el permiso aunque alguno de sus roles se lo dé. */
    REVOCADO
}
