package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.revision.DocumentoVerificable;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Certificado de antecedentes penales del Registro Nacional de Reincidencia: número y fecha de emisión.
 *
 * <p>No dice si registra antecedentes: eso lo comprueba el revisor en el certificado, no lo declara la persona. Si
 * los registra, lo rechaza con la causa {@code REGISTRA_ANTECEDENTES}.
 *
 * <p>El Registro informa una validez de 5 días hábiles, pero la decide quien recibe el certificado. Por política de
 * Mueve se acepta durante {@link #VIGENCIA} desde su emisión.
 */
@EqualsAndHashCode
public final class CertificadoAntecedentesVO implements DocumentoVerificable {

    /** Política de Mueve: un certificado se acepta hasta un año después de emitido. */
    public static final Period VIGENCIA = Period.ofYears(1);

    private static final Pattern NUMERO = Pattern.compile("^[A-Z0-9][A-Z0-9\\-]{3,29}$");

    private final String numero;
    private final LocalDate fechaEmision;

    private CertificadoAntecedentesVO(String numero, LocalDate fechaEmision, LocalDate hoy) {
        if (numero == null || numero.isBlank()) {
            throw new ValorInvalidoException("numeroCertificadoAntecedentes", "es obligatorio");
        }
        String n = numero.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        if (!NUMERO.matcher(n).matches()) {
            throw new ValorInvalidoException("numeroCertificadoAntecedentes",
                    "debe tener entre 4 y 30 letras, números o guiones");
        }
        Valores.requerido("emisionCertificadoAntecedentes", fechaEmision);
        if (fechaEmision.isAfter(hoy)) {
            throw new ValorInvalidoException("emisionCertificadoAntecedentes", "no puede ser futura");
        }
        this.numero = n;
        this.fechaEmision = fechaEmision;
    }

    public static CertificadoAntecedentesVO of(String numero, LocalDate fechaEmision) {
        return of(numero, fechaEmision, Clock.systemDefaultZone());
    }

    public static CertificadoAntecedentesVO of(String numero, LocalDate fechaEmision, Clock reloj) {
        return new CertificadoAntecedentesVO(numero, fechaEmision, LocalDate.now(reloj));
    }

    @Override
    public String nombre() {
        return "el certificado de antecedentes penales";
    }

    /** Último día en que Mueve acepta el certificado. */
    public LocalDate getFechaVencimiento() {
        return fechaEmision.plus(VIGENCIA);
    }

    /** Emitido y no vencido ese día (inclusive). */
    @Override
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isBefore(fechaEmision) && !fecha.isAfter(getFechaVencimiento());
    }

    public String getNumero() {
        return numero;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }
}
