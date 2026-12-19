package com.mueve.app.autorizacion.rol.command.shared.domain.exception;

import com.mueve.app.autorizacion.shared.domain.errorcode.AutorizacionErrorCode;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * No existe el rol que se asigna al registrarse con un perfil. Es un error de configuración del servidor
 * (los crea la migración V10), por eso responde 500.
 */
public class RolInicialNoConfiguradoException extends DomainException {

    public RolInicialNoConfiguradoException(NombreRolVO nombre) {
        super(AutorizacionErrorCode.ROL_INICIAL_NO_CONFIGURADO, "No existe el rol " + nombre + " que se asigna al registrarse");
    }
}
