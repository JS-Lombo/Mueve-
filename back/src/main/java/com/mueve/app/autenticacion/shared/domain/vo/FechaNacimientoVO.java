package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

/**
 * Fecha de nacimiento: no puede ser futura ni de hace más de {@value #EDAD_MAXIMA} años.
 * Recibe un {@link Clock} para que las reglas que dependen de "hoy" sean deterministas en las pruebas.
 */
@EqualsAndHashCode
public final class FechaNacimientoVO {

    public static final int EDAD_MAXIMA = 120;
    private static final String CAMPO = "fechaNacimiento";

    private final LocalDate valor;

    private FechaNacimientoVO(LocalDate valor, LocalDate hoy) {
        if (valor == null) {
            throw new ValorInvalidoException(CAMPO, "es obligatoria");
        }
        if (valor.isAfter(hoy)) {
            throw new ValorInvalidoException(CAMPO, "no puede ser una fecha futura");
        }
        if (valor.isBefore(hoy.minusYears(EDAD_MAXIMA))) {
            throw new ValorInvalidoException(CAMPO, "no puede ser de hace más de " + EDAD_MAXIMA + " años");
        }
        this.valor = valor;
    }

    public static FechaNacimientoVO of(LocalDate valor) {
        return of(valor, Clock.systemDefaultZone());
    }

    public static FechaNacimientoVO of(LocalDate valor, Clock reloj) {
        return new FechaNacimientoVO(valor, LocalDate.now(reloj));
    }

    /**
     * Edad cumplida en una fecha dada (útil, por ejemplo, para exigir mayoría de edad a un conductor).
     */
    public int edadEn(LocalDate fecha) {
        return Period.between(valor, fecha).getYears();
    }

    public LocalDate getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
