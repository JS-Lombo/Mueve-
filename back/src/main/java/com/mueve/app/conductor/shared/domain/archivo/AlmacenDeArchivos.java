package com.mueve.app.conductor.shared.domain.archivo;

/**
 * Puerto de salida: guarda los archivos privados de los documentos fuera de la base de datos.
 *
 * <p>Acompaña a la operación en curso: si esta se deshace, lo guardado se borra; y lo descartado se borra solo cuando
 * la operación se confirma. Así no quedan documentos sin su archivo ni archivos personales sueltos.
 */
public interface AlmacenDeArchivos {

    void guardar(ArchivoRecibido archivo);

    /** Borra un archivo que ya no hace falta, por ejemplo el de un documento reemplazado antes de su revisión. */
    void descartar(ArchivoDeDocumento archivo);
}
