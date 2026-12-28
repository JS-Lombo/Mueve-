package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Seguro obligatorio de responsabilidad civil del vehículo (Ley 24.449, art. 68): aseguradora,
 * número de póliza y fecha de vencimiento.
 */
@EqualsAndHashCode
public final class SeguroObligatorioVO implements DocumentoVerificable {

    private static final Pattern POLIZA = Pattern.compile("^[A-Z0-9][A-Z0-9\\-/.]{2,29}$");

    private final String aseguradora;
    private final String numeroPoliza;
    private final LocalDate fechaVencimiento;

    private SeguroObligatorioVO(String aseguradora, String numeroPoliza, LocalDate fechaVencimiento) {
        this.aseguradora = Valores.texto("aseguradora", aseguradora, 2, 80);
        if (numeroPoliza == null || numeroPoliza.isBlank()) {
            throw new ValorInvalidoException("numeroPoliza", "es obligatorio");
        }
        String poliza = numeroPoliza.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        if (!POLIZA.matcher(poliza).matches()) {
            throw new ValorInvalidoException("numeroPoliza", "debe tener entre 3 y 30 letras, números, guiones, barras o puntos");
        }
        this.numeroPoliza = poliza;
        this.fechaVencimiento = Valores.requerido("vencimientoSeguro", fechaVencimiento);
    }

    public static SeguroObligatorioVO of(String aseguradora, String numeroPoliza, LocalDate fechaVencimiento) {
        return new SeguroObligatorioVO(aseguradora, numeroPoliza, fechaVencimiento);
    }

    @Override
    public String nombre() {
        return "el seguro obligatorio";
    }

    /** Vigente hasta el día de vencimiento, inclusive. */
    @Override
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isAfter(fechaVencimiento);
    }

    public String getAseguradora() {
        return aseguradora;
    }

    public String getNumeroPoliza() {
        return numeroPoliza;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }
}
