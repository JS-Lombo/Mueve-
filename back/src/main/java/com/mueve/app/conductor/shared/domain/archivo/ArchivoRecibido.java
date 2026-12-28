package com.mueve.app.conductor.shared.domain.archivo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Foto o PDF que envió una persona, ya validado y con su lugar en el almacén asignado, pero todavía sin guardar.
 */
public final class ArchivoRecibido {

    public static final int TAMANO_MAXIMO = 10 * 1024 * 1024;

    private static final String CARPETA = "documentos/";

    private final ArchivoDeDocumento referencia;
    private final byte[] contenido;

    private ArchivoRecibido(ArchivoDeDocumento referencia, byte[] contenido) {
        this.referencia = referencia;
        this.contenido = contenido;
    }

    /**
     * @param campo nombre del dato en la solicitud, para indicar cuál falló
     */
    public static ArchivoRecibido of(String campo, byte[] contenido) {
        if (contenido == null || contenido.length == 0) {
            throw new ValorInvalidoException(campo, "es obligatorio");
        }
        if (contenido.length > TAMANO_MAXIMO) {
            throw new ValorInvalidoException(campo, "no puede superar los 10 MB");
        }
        TipoDeArchivo tipo = TipoDeArchivo.de(contenido)
                .orElseThrow(() -> new ValorInvalidoException(campo, "debe ser un PDF o una imagen JPG o PNG"));
        String clave = CARPETA + UUID.randomUUID() + "." + tipo.getExtension();
        return new ArchivoRecibido(new ArchivoDeDocumento(clave, tipo, contenido.length, huellaDe(contenido)),
                contenido.clone());
    }

    /** Como {@link #of}, pero solo acepta el PDF original, que conserva la firma digital de quien lo emitió. */
    public static ArchivoRecibido pdf(String campo, byte[] contenido) {
        ArchivoRecibido archivo = of(campo, contenido);
        if (archivo.referencia.tipo() != TipoDeArchivo.PDF) {
            throw new ValorInvalidoException(campo, "debe ser el PDF original");
        }
        return archivo;
    }

    private static String huellaDe(byte[] contenido) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(contenido));
        } catch (NoSuchAlgorithmException sinSha256) {
            throw new IllegalStateException("Toda JVM incluye SHA-256", sinSha256);
        }
    }

    public ArchivoDeDocumento getReferencia() {
        return referencia;
    }

    public byte[] getContenido() {
        return contenido.clone();
    }
}
