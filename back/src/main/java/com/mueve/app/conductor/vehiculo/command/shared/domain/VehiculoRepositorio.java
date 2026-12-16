package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.shared.domain.identificador.ConductorId;

import java.util.Optional;

/**
 * Puerto de salida: persistencia del agregado {@link Vehiculo}.
 */
public interface VehiculoRepositorio {

    void guardar(Vehiculo vehiculo);

    Optional<Vehiculo> buscarPorId(VehiculoId id);

    Optional<Vehiculo> buscarPorConductorId(ConductorId conductorId);

    boolean existeConPatente(PatenteVO patente);

    boolean existeParaConductor(ConductorId conductorId);
}
