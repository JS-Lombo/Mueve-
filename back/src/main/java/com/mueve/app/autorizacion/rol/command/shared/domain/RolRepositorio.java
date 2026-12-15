package com.mueve.app.autorizacion.rol.command.shared.domain;

import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: persistencia del agregado {@link Rol}.
 */
public interface RolRepositorio {

    void guardar(Rol rol);

    Optional<Rol> buscarPorId(RolId id);

    Optional<Rol> buscarPorNombre(NombreRolVO nombre);

    /** Devuelve los roles que existan entre los indicados; los que no existan se omiten. */
    List<Rol> buscarPorIds(Collection<RolId> ids);

    boolean existeConNombre(NombreRolVO nombre);
}
