package com.mueve.app.conductor.conductor.command.shared.domain.verificacion;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;

/**
 * Puerto para comprobar un documento contra una fuente externa (por ejemplo, RENAPER para la identidad). Hay como
 * máximo un adaptador por tipo de documento; los que no tienen los revisa siempre una persona.
 */
public interface VerificadorDeDocumentos {

    /** Con qué nombre queda registrado como revisor: {@code "RENAPER"}. */
    String nombre();

    TipoDocumentoConductor documentoQueVerifica();

    /** Si la fuente no responde puede lanzar una excepción: el documento queda para una persona. */
    ResultadoDeVerificacion verificar(DocumentoPorVerificar documento);
}
