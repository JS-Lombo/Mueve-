package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Licencia Nacional de Conducir: número, clases que habilita y fecha de vencimiento.
 */
@EqualsAndHashCode
public final class LicenciaConducirVO implements DocumentoVerificable {

    private static final Pattern NUMERO = Pattern.compile("^[0-9]{5,20}$");

    private final String numero;
    private final Set<ClaseLicencia> clases;
    private final LocalDate fechaVencimiento;

    private LicenciaConducirVO(String numero, Set<ClaseLicencia> clases, LocalDate fechaVencimiento) {
        if (numero == null || numero.isBlank()) {
            throw new ValorInvalidoException("numeroLicencia", "es obligatorio");
        }
        String n = numero.replaceAll("[\\s.\\-]", "");
        if (!NUMERO.matcher(n).matches()) {
            throw new ValorInvalidoException("numeroLicencia", "debe tener entre 5 y 20 dígitos");
        }
        if (clases == null || clases.isEmpty() || clases.stream().anyMatch(Objects::isNull)) {
            throw new ValorInvalidoException("clasesLicencia", "debe tener al menos una clase");
        }
        this.numero = n;
        this.clases = Collections.unmodifiableSet(EnumSet.copyOf(clases));
        this.fechaVencimiento = Valores.requerido("vencimientoLicencia", fechaVencimiento);
    }

    public static LicenciaConducirVO of(String numero, Set<ClaseLicencia> clases, LocalDate fechaVencimiento) {
        return new LicenciaConducirVO(numero, clases, fechaVencimiento);
    }

    /** Si alguna de sus clases permite conducir ese tipo de vehículo. */
    public boolean habilitaPara(TipoVehiculo tipoVehiculo) {
        return clases.stream().anyMatch(tipoVehiculo::admiteClase);
    }

    @Override
    public String nombre() {
        return "la licencia de conducir";
    }

    /** Vigente hasta el día de vencimiento, inclusive. */
    @Override
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isAfter(fechaVencimiento);
    }

    public String getNumero() {
        return numero;
    }

    public Set<ClaseLicencia> getClases() {
        return clases;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }
}
