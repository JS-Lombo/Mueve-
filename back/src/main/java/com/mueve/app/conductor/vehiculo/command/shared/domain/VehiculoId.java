package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import java.util.UUID;

/**
 * Identidad de un vehículo.
 */
public record VehiculoId(UUID valor) {

    public VehiculoId {
        if (valor == null) {
            throw new ValorInvalidoException("vehiculoId", "es obligatorio");
        }
    }

    public static VehiculoId nuevo() {
        return new VehiculoId(UUID.randomUUID());
    }

    public static VehiculoId of(UUID valor) {
        return new VehiculoId(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
