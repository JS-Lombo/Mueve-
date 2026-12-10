package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Licencia de conducción: número, categorías que habilita y fecha de vencimiento.
 */
@EqualsAndHashCode
public final class LicenciaConduccionVO {

    private static final Pattern NUMERO = Pattern.compile("^[0-9]{5,20}$");

    private final String numero;
    private final Set<CategoriaLicencia> categorias;
    private final LocalDate fechaVencimiento;

    private LicenciaConduccionVO(String numero, Set<CategoriaLicencia> categorias, LocalDate fechaVencimiento) {
        if (numero == null || numero.isBlank()) {
            throw new ValorInvalidoException("numeroLicencia", "es obligatorio");
        }
        String n = numero.replaceAll("[\\s.\\-]", "");
        if (!NUMERO.matcher(n).matches()) {
            throw new ValorInvalidoException("numeroLicencia", "debe tener entre 5 y 20 dígitos");
        }
        if (categorias == null || categorias.isEmpty()) {
            throw new ValorInvalidoException("categoriasLicencia", "debe tener al menos una categoría");
        }
        this.numero = n;
        this.categorias = Collections.unmodifiableSet(EnumSet.copyOf(categorias));
        this.fechaVencimiento = Valores.requerido("vencimientoLicencia", fechaVencimiento);
    }

    public static LicenciaConduccionVO of(String numero, Set<CategoriaLicencia> categorias, LocalDate fechaVencimiento) {
        return new LicenciaConduccionVO(numero, categorias, fechaVencimiento);
    }

    /** Si alguna de sus categorías permite conducir ese tipo de vehículo. */
    public boolean habilitaPara(TipoVehiculo tipoVehiculo) {
        return categorias.stream().anyMatch(tipoVehiculo::admiteCategoria);
    }

    /** Vigente hasta el día de vencimiento, inclusive. */
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isAfter(fechaVencimiento);
    }

    public String getNumero() {
        return numero;
    }

    public Set<CategoriaLicencia> getCategorias() {
        return categorias;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }
}
