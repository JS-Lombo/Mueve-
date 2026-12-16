package com.mueve.app.autenticacion.usuario.command.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * Ya hay una persona registrada con ese documento de identidad. El mensaje no repite el número por privacidad.
 */
public class DocumentoIdentidadYaRegistradoException extends ReglaDeNegocioException {

    public DocumentoIdentidadYaRegistradoException() {
        super(CodigoError.DOCUMENTO_IDENTIDAD_YA_REGISTRADO, CodigoError.DOCUMENTO_IDENTIDAD_YA_REGISTRADO.getDescripcion());
    }
}
