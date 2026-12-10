package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Documento de identidad: tipo + número. Dos personas no pueden compartir el mismo documento.
 * El número se normaliza sin espacios, puntos ni guiones y en mayúsculas.
 */
@EqualsAndHashCode
public final class DocumentoIdentidadVO {

    public static final int MIN = 5;
    public static final int MAX = 20;
    private static final String CAMPO_NUMERO = "numeroDocumento";
    private static final Pattern NUMERICO = Pattern.compile("^[0-9]+$");
    private static final Pattern ALFANUMERICO = Pattern.compile("^[A-Z0-9]+$");

    private final TipoDocumento tipo;
    private final String numero;

    private DocumentoIdentidadVO(TipoDocumento tipo, String raw) {
        this.tipo = Valores.requerido("tipoDocumento", tipo);
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO_NUMERO, "es obligatorio");
        }
        String v = raw.replaceAll("[\\s.\\-]", "").toUpperCase(Locale.ROOT);
        if (v.length() < MIN || v.length() > MAX) {
            throw new ValorInvalidoException(CAMPO_NUMERO, "debe tener entre " + MIN + " y " + MAX + " caracteres");
        }
        if (tipo.esSoloNumerico() && !NUMERICO.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO_NUMERO, "solo admite dígitos para " + tipo);
        }
        if (!ALFANUMERICO.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO_NUMERO, "solo admite letras y dígitos");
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
