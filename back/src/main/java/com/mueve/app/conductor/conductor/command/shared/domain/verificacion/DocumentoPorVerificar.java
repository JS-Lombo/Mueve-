package com.mueve.app.conductor.conductor.command.shared.domain.verificacion;

import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;

import java.util.List;

/**
 * Lo que necesita un {@link VerificadorDeDocumentos}: el documento, sus archivos y de quién dice ser.
 */
public record DocumentoPorVerificar(IdentidadVO identidad, DocumentoVerificable documento,
                                    List<ArchivoDeDocumento> archivos) {
}
