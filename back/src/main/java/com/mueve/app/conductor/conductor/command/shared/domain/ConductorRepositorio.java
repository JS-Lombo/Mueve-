package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.util.Optional;

/**
 * Puerto de salida: persistencia del agregado {@link Conductor}.
 */
public interface ConductorRepositorio {

    /** Guarda el conductor y publica sus eventos de dominio. */
    void guardar(Conductor conductor);

    Optional<Conductor> buscarPorId(ConductorId id);

    Optional<Conductor> buscarPorUsuarioId(UsuarioId usuarioId);

    boolean existeParaUsuario(UsuarioId usuarioId);

    boolean existeConDni(DniVO dni);

    boolean existeConCuil(CuilVO cuil);

    boolean existeConNumeroDeLicencia(String numeroLicencia);
}
