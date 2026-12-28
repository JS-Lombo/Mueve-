package com.mueve.app.autenticacion.sesion.command.shared.domain;

import java.util.Optional;

/**
 * Puerto de salida: persistencia del agregado {@link Sesion}.
 */
public interface SesionRepositorio {

    void guardar(Sesion sesion);

    Optional<Sesion> buscarPorId(SesionId id);
}
