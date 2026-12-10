package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

/**
 * Estado de la cuenta de un usuario dentro de la aplicación.
 *
 * <pre>
 *   ACTIVO ──desactivar──► DESACTIVADO ──reactivar──► ACTIVO
 *   ACTIVO / DESACTIVADO ──bloquear(motivo)──► BLOQUEADO ──desbloquear──► ACTIVO
 * </pre>
 */
public enum EstadoUsuarioSistema {

    /** Puede usar la aplicación. */
    ACTIVO(true),
    /** Pausó o cerró su cuenta; puede reactivarla. */
    DESACTIVADO(false),
    /** Un administrador le retiró el acceso por un motivo; solo un administrador puede desbloquearlo. */
    BLOQUEADO(false);

    private final boolean permiteOperar;

    EstadoUsuarioSistema(boolean permiteOperar) {
        this.permiteOperar = permiteOperar;
    }

    public boolean permiteOperar() {
        return permiteOperar;
    }
}
