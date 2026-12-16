package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.ClaseLicencia;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Object Mother de conductores. DNI, CUIL y número de licencia son aleatorios en cada llamada
 * para no chocar con las restricciones UNIQUE.
 */
public final class ConductorMadre {

    public static final LocalDate VENCIMIENTO_LICENCIA = LocalDate.of(2030, 6, 30);
    public static final LocalDate EMISION_CERTIFICADO = LocalDate.of(2026, 6, 1);
    private static final int[] PESOS_CUIL = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    private ConductorMadre() {
    }

    public static DniVO unDni() {
        return DniVO.of(String.valueOf(ThreadLocalRandom.current().nextInt(10_000_000, 99_999_999)));
    }

    /** CUIL válido (prefijo 20) para ese DNI; si el dígito verificador daría 10 usa el prefijo 23. */
    public static CuilVO unCuilPara(DniVO dni) {
        for (String prefijo : new String[]{"20", "27", "24", "23"}) {
            String base = prefijo + dni.conOchoDigitos();
            int suma = 0;
            for (int i = 0; i < PESOS_CUIL.length; i++) {
                suma += Character.getNumericValue(base.charAt(i)) * PESOS_CUIL[i];
            }
            int digito = 11 - suma % 11;
            if (digito != 10) {
                return CuilVO.of(base + (digito == 11 ? 0 : digito));
            }
        }
        throw new IllegalStateException("No se pudo armar un CUIL para el DNI " + dni);
    }

    public static LicenciaConducirVO unaLicencia(ClaseLicencia... clases) {
        long numero = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
        Set<ClaseLicencia> conjunto = EnumSet.noneOf(ClaseLicencia.class);
        conjunto.addAll(Set.of(clases));
        return LicenciaConducirVO.of(String.valueOf(numero), conjunto, VENCIMIENTO_LICENCIA);
    }

    public static CertificadoAntecedentesVO unCertificadoSinAntecedentes() {
        return CertificadoAntecedentesVO.of("RNR-" + ThreadLocalRandom.current().nextInt(100_000, 999_999),
                EMISION_CERTIFICADO, false);
    }

    public static CertificadoAntecedentesVO unCertificadoConAntecedentes() {
        return CertificadoAntecedentesVO.of("RNR-" + ThreadLocalRandom.current().nextInt(100_000, 999_999),
                EMISION_CERTIFICADO, true);
    }

    public static Conductor unConductorPendiente(ClaseLicencia... clases) {
        return unConductorPendienteCon(unCertificadoSinAntecedentes(), clases);
    }

    public static Conductor unConductorPendienteCon(CertificadoAntecedentesVO certificado, ClaseLicencia... clases) {
        DniVO dni = unDni();
        return Conductor.registrar(ConductorId.nuevo(), UsuarioId.nuevo(), dni, unCuilPara(dni),
                unaLicencia(clases), certificado);
    }

    public static Conductor unConductorHabilitado(ClaseLicencia... clases) {
        Conductor conductor = unConductorPendiente(clases);
        conductor.aprobar();
        conductor.extraerEventos();
        return conductor;
    }
}
