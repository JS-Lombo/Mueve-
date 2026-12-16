package com.mueve.app.autorizacion.rol.command.shared.domain.exception;

import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * Se intentó quitar el último permiso de un rol.
 */
public class RolSinPermisosException extends ReglaDeNegocioException {

    public RolSinPermisosException(NombreRolVO nombre) {
        super(CodigoError.ROL_SIN_PERMISOS, "El rol " + nombre + " debe conservar al menos un permiso");
    }
}
