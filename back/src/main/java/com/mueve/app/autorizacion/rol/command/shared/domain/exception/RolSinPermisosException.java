package com.mueve.app.autorizacion.rol.command.shared.domain.exception;

import com.mueve.app.autorizacion.shared.domain.errorcode.AutorizacionErrorCode;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Se intentó quitar el último permiso de un rol.
 */
public class RolSinPermisosException extends DomainException {

    public RolSinPermisosException(NombreRolVO nombre) {
        super(AutorizacionErrorCode.ROL_SIN_PERMISOS, "El rol " + nombre + " debe conservar al menos un permiso");
    }
}
