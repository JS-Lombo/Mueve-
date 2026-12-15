package com.mueve.app.autorizacion.rol.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Traduce el modelo {@link Rol} a/desde {@link RolEntity}.
 */
@Component
class RolMapper {

    RolEntity aEntidad(Rol rol) {
        return new RolEntity(
                rol.getId().valor(),
                rol.getVersion(),
                rol.getNombre().getValor(),
                rol.getDescripcion().getValor(),
                rol.getPermisos().stream().map(Permiso::name).collect(Collectors.toSet()));
    }

    Rol aModelo(RolEntity entidad) {
        return Rol.reconstituir(
                RolId.of(entidad.getId()),
                entidad.getVersion(),
                NombreRolVO.of(entidad.getNombre()),
                DescripcionRolVO.of(entidad.getDescripcion()),
                entidad.getPermisos().stream().map(Permiso::valueOf).collect(Collectors.toSet()));
    }
}
