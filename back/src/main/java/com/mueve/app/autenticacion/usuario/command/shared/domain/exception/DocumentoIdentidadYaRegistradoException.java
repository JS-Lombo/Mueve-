package com.mueve.app.autenticacion.usuario.command.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Ya hay una persona registrada con ese documento de identidad. El mensaje no repite el número por privacidad.
 */
public class DocumentoIdentidadYaRegistradoException extends DomainException {

    public DocumentoIdentidadYaRegistradoException() {
        super(AutenticacionErrorCode.DOCUMENTO_IDENTIDAD_YA_REGISTRADO, AutenticacionErrorCode.DOCUMENTO_IDENTIDAD_YA_REGISTRADO.getDescripcion());
    }
}
