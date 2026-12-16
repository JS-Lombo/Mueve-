package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Patente (dominio) argentina, normalizada en mayúsculas y sin espacios ni guiones.
 * <ul>
 *   <li>Autos, camionetas y camiones: {@code ABC123} (1995–2016) o {@code AB123CD} (Mercosur).</li>
 *   <li>Motocicletas: {@code 123ABC} (anterior) o {@code A123BCD} (Mercosur).</li>
 * </ul>
 */
@EqualsAndHashCode
public final class PatenteVO {

    private static final String CAMPO = "patente";
    private static final Pattern AUTOMOTOR = Pattern.compile("^([A-Z]{3}[0-9]{3}|[A-Z]{2}[0-9]{3}[A-Z]{2})$");
    private static final Pattern MOTOCICLETA = Pattern.compile("^([0-9]{3}[A-Z]{3}|[A-Z][0-9]{3}[A-Z]{3})$");

    private final String valor;

    private PatenteVO(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO, "es obligatoria");
        }
        String v = raw.replaceAll("[\\s\\-]", "").toUpperCase(Locale.ROOT);
        if (!AUTOMOTOR.matcher(v).matches() && !MOTOCICLETA.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO,
                    "debe tener formato ABC123 o AB123CD (automotor), o 123ABC o A123BCD (motocicleta)");
        }
        this.valor = v;
    }

    public static PatenteVO of(String raw) {
        return new PatenteVO(raw);
    }

    public boolean esDeMotocicleta() {
        return MOTOCICLETA.matcher(valor).matches();
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
