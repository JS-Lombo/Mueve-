package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Se intentó un cambio de estado que la máquina de estados del conductor no permite.
 */
public class TransicionDeEstadoDeConductorInvalidaException extends DomainException {

    private final EstadoConductor estadoActual;

    public TransicionDeEstadoDeConductorInvalidaException(String accion, EstadoConductor estadoActual) {
        super(ConductorErrorCode.TRANSICION_DE_ESTADO_DE_CONDUCTOR_INVALIDA, "No se puede " + accion + " un conductor en estado " + estadoActual);
        this.estadoActual = estadoActual;
    }

    public EstadoConductor getEstadoActual() {
        return estadoActual;
    }
}
