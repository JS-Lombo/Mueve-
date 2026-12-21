package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.util.Locale;

/**
 * Documento de identidad argentino: tipo ({@link TipoDocumento#DNI} o {@link TipoDocumento#PASAPORTE}) y
 * número. Dos personas no pueden compartir el mismo documento.
 *
 * <p>El número se normaliza sin espacios, puntos ni guiones y en mayúsculas: el DNI "30.111.222" se guarda
 * como "30111222". Los ceros a la izquierda del DNI se descartan ("07.123.456" es "7123456").
 */
@EqualsAndHashCode
public final class DocumentoIdentidadVO {

    private static final String CAMPO_NUMERO = "numeroDocumento";

    private final TipoDocumento tipo;
    private final String numero;

    private DocumentoIdentidadVO(TipoDocumento tipo, String raw) {
        this.tipo = Valores.requerido("tipoDocumento", tipo);
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO_NUMERO, "es obligatorio");
        }
        String v = raw.replaceAll("[\\s.\\-]", "").toUpperCase(Locale.ROOT);
        if (tipo == TipoDocumento.DNI) {
            v = v.replaceFirst("^0+", "");
        }
        if (!tipo.admite(v)) {
            throw new ValorInvalidoException(CAMPO_NUMERO, "el " + tipo + " " + tipo.getReglaDeFormato());
        }
        this.numero = v;
    }

    public static DocumentoIdentidadVO of(TipoDocumento tipo, String numero) {
        return new DocumentoIdentidadVO(tipo, numero);
    }

    public TipoDocumento getTipo() {
        return tipo;
    }

    public String getNumero() {
        return numero;
    }

    @Override
    public String toString() {
        return tipo + " " + numero;
    }
}
