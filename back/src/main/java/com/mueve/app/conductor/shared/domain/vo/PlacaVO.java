package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Placa de un vehículo en formato colombiano, normalizada en mayúsculas y sin espacios ni guiones.
 * <ul>
 *   <li>Carros, camionetas y camiones: {@code ABC123}.</li>
 *   <li>Motocicletas: {@code ABC12D} (o {@code ABC12} en placas antiguas).</li>
 * </ul>
 */
@EqualsAndHashCode
public final class PlacaVO {

    private static final String CAMPO = "placa";
    private static final Pattern AUTOMOVIL = Pattern.compile("^[A-Z]{3}[0-9]{3}$");
    private static final Pattern MOTOCICLETA = Pattern.compile("^[A-Z]{3}[0-9]{2}[A-Z]?$");

    private final String valor;

    private PlacaVO(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO, "es obligatoria");
        }
        String v = raw.replaceAll("[\\s\\-]", "").toUpperCase(Locale.ROOT);
        if (!AUTOMOVIL.matcher(v).matches() && !MOTOCICLETA.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO, "debe tener formato ABC123 (automóvil) o ABC12D (motocicleta)");
        }
        this.valor = v;
    }

    public static PlacaVO of(String raw) {
        return new PlacaVO(raw);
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
