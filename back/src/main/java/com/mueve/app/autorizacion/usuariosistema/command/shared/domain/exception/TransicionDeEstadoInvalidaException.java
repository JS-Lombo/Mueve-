package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception;

import com.mueve.app.autorizacion.shared.domain.errorcode.AutorizacionErrorCode;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Se intentó un cambio de estado que la máquina de estados del usuario del sistema no permite.
 */
public class TransicionDeEstadoInvalidaException extends DomainException {

    private final String accion;
    private final EstadoUsuarioSistema estadoActual;

    public TransicionDeEstadoInvalidaException(String accion, EstadoUsuarioSistema estadoActual) {
        super(AutorizacionErrorCode.TRANSICION_DE_ESTADO_DE_USUARIO_SISTEMA_INVALIDA, "No se puede " + accion + " un usuario del sistema en estado " + estadoActual);
        this.accion = accion;
        this.estadoActual = estadoActual;
    }

    public String getAccion() {
        return accion;
    }

    public EstadoUsuarioSistema getEstadoActual() {
        return estadoActual;
    }
}
