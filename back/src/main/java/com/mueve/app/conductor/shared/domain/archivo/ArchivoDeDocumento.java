package com.mueve.app.conductor.shared.domain.archivo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Referencia a un archivo privado: dónde está en el almacén y cómo comprobar que no cambió. El contenido no pasa por
 * la base de datos.
 *
 * @param clave  ubicación en el almacén; aleatoria, sin datos de la persona
 * @param tamano en bytes
 * @param huella SHA-256 del contenido, en hexadecimal
 */
public record ArchivoDeDocumento(String clave, TipoDeArchivo tipo, long tamano, String huella) {

    public ArchivoDeDocumento {
        requerido("claveArchivo", clave);
        requerido("tipoArchivo", tipo);
        requerido("huellaArchivo", huella);
        if (tamano <= 0) {
            throw new ValorInvalidoException("tamanoArchivo", "debe ser mayor que cero");
        }
    }
}
