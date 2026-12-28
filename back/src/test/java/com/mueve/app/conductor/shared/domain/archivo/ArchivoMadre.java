package com.mueve.app.conductor.shared.domain.archivo;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Object Mother de archivos: contenidos distintos en cada llamada, con la firma de su formato.
 */
public final class ArchivoMadre {

    private ArchivoMadre() {
    }

    public static byte[] unPdf() {
        return ("%PDF-1.7 " + UUID.randomUUID()).getBytes(StandardCharsets.US_ASCII);
    }

    public static byte[] unaFoto() {
        byte[] foto = ("..." + UUID.randomUUID()).getBytes(StandardCharsets.US_ASCII);
        foto[0] = (byte) 0xFF;
        foto[1] = (byte) 0xD8;
        foto[2] = (byte) 0xFF;
        return foto;
    }

    public static ArchivoDeDocumento unaReferencia() {
        return ArchivoRecibido.of("archivo", unaFoto()).getReferencia();
    }
}
