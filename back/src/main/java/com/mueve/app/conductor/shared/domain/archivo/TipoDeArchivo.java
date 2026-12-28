package com.mueve.app.conductor.shared.domain.archivo;

import java.util.Arrays;
import java.util.Optional;

/**
 * Formatos en los que se acepta la foto o el PDF de un documento. Se reconocen por su contenido (los primeros bytes),
 * no por el nombre ni el tipo que declara quien lo envía.
 */
public enum TipoDeArchivo {

    PDF("application/pdf", "pdf", new byte[]{'%', 'P', 'D', 'F', '-'}),
    JPEG("image/jpeg", "jpg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
    PNG("image/png", "png", new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'});

    private final String tipoDeContenido;
    private final String extension;
    private final byte[] firma;

    TipoDeArchivo(String tipoDeContenido, String extension, byte[] firma) {
        this.tipoDeContenido = tipoDeContenido;
        this.extension = extension;
        this.firma = firma;
    }

    static Optional<TipoDeArchivo> de(byte[] contenido) {
        return Arrays.stream(values()).filter(tipo -> tipo.coincideCon(contenido)).findFirst();
    }

    private boolean coincideCon(byte[] contenido) {
        return contenido.length > firma.length
                && Arrays.equals(contenido, 0, firma.length, firma, 0, firma.length);
    }

    public String getTipoDeContenido() {
        return tipoDeContenido;
    }

    public String getExtension() {
        return extension;
    }
}
