package com.mueve.app.autenticacion.sesion.command.shared.domain;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;

import java.time.Duration;

/**
 * Cuánto vale una sesión sin renovarse. Cada renovación vuelve a contar el plazo completo, así que una persona
 * que abre la app al menos una vez dentro de ese plazo no vuelve a iniciar sesión.
 */
public record PoliticaDeSesion(Duration duracion) {

    public PoliticaDeSesion {
        Valores.requerido("duracion", duracion);
        if (duracion.isNegative() || duracion.isZero()) {
            throw new ValorInvalidoException("duracion", "debe ser positiva");
        }
    }
}
