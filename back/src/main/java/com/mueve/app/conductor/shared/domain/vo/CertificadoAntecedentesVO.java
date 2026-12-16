package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Certificado de antecedentes penales del Registro Nacional de Reincidencia: número, fecha de emisión
 * y si registra antecedentes.
 *
 * <p>El certificado no tiene vencimiento legal; Mueve lo acepta durante {@link #VIGENCIA} desde su emisión.
 */
@EqualsAndHashCode
public final class CertificadoAntecedentesVO {

    /** Política de Mueve: un certificado se acepta hasta un año después de emitido. */
    public static final Period VIGENCIA = Period.ofYears(1);

    private static final Pattern NUMERO = Pattern.compile("^[A-Z0-9][A-Z0-9\\-]{3,29}$");

    private final String numero;
    private final LocalDate fechaEmision;
    private final boolean registraAntecedentes;

    private CertificadoAntecedentesVO(String numero, LocalDate fechaEmision, boolean registraAntecedentes,
                                      LocalDate hoy) {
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
        this.registraAntecedentes = registraAntecedentes;
    }

    public static CertificadoAntecedentesVO of(String numero, LocalDate fechaEmision, boolean registraAntecedentes) {
        return of(numero, fechaEmision, registraAntecedentes, Clock.systemDefaultZone());
    }

    public static CertificadoAntecedentesVO of(String numero, LocalDate fechaEmision, boolean registraAntecedentes,
                                               Clock reloj) {
        return new CertificadoAntecedentesVO(numero, fechaEmision, registraAntecedentes, LocalDate.now(reloj));
    }

    /** Último día en que Mueve acepta el certificado. */
    public LocalDate getFechaVencimiento() {
        return fechaEmision.plus(VIGENCIA);
    }

    /** Emitido y no vencido ese día (inclusive). */
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isBefore(fechaEmision) && !fecha.isAfter(getFechaVencimiento());
    }

    public boolean registraAntecedentes() {
        return registraAntecedentes;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }
}
