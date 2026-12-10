package com.mueve.app.shared.domain.identificador;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import java.util.UUID;

/**
 * Identidad de un conductor. Vive en el shared kernel porque otros bounded contexts
 * (por ejemplo, envios) referencian al conductor solo por su identidad.
 */
public record ConductorId(UUID valor) {

    public ConductorId {
        if (valor == null) {
            throw new ValorInvalidoException("conductorId", "es obligatorio");
        }
    }

    public static ConductorId nuevo() {
        return new ConductorId(UUID.randomUUID());
    }

    public static ConductorId of(UUID valor) {
        return new ConductorId(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
