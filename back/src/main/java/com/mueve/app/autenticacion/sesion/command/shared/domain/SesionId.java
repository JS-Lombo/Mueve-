package com.mueve.app.autenticacion.sesion.command.shared.domain;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import java.util.UUID;

/**
 * Identidad de una {@link Sesion}.
 */
public record SesionId(UUID valor) {

    public SesionId {
        if (valor == null) {
            throw new ValorInvalidoException("sesionId", "es obligatorio");
        }
    }

    public static SesionId nuevo() {
        return new SesionId(UUID.randomUUID());
    }

    public static SesionId of(UUID valor) {
        return new SesionId(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
