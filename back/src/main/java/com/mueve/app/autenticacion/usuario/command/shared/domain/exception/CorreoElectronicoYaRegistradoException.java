package com.mueve.app.autenticacion.usuario.command.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Ya hay una persona registrada con ese correo electrónico.
 */
public class CorreoElectronicoYaRegistradoException extends DomainException {

    public CorreoElectronicoYaRegistradoException(CorreoElectronicoVO correoElectronico) {
        super(AutenticacionErrorCode.CORREO_ELECTRONICO_YA_REGISTRADO,
                "El correo electrónico " + correoElectronico.getValor() + " ya está registrado");
    }
}
