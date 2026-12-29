package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.ClaseLicencia;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Object Mother de conductores. DNI, CUIL y número de licencia son aleatorios en cada llamada
 * para no chocar con las restricciones UNIQUE.
 */
public final class ConductorMadre {

    public static final LocalDate VENCIMIENTO_LICENCIA = LocalDate.of(2030, 6, 30);
    public static final LocalDate EMISION_CERTIFICADO = LocalDate.of(2026, 6, 1);
    public static final LocalDate HOY = LocalDate.of(2026, 12, 10);
    public static final Clock RELOJ = relojEn(HOY);
    public static final Revisor REVISOR = Revisor.persona(UsuarioId.nuevo());
    private static final int[] PESOS_CUIL = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    private ConductorMadre() {
    }

    public static Clock relojEn(LocalDate fecha) {
        ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");
        return Clock.fixed(fecha.atStartOfDay(zona).toInstant(), zona);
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

    public static IdentidadVO unaIdentidad() {
        DniVO dni = unDni();
        return IdentidadVO.of(dni, unCuilPara(dni));
    }

    public static CertificadoAntecedentesVO unCertificado() {
        return CertificadoAntecedentesVO.of("RNR-" + ThreadLocalRandom.current().nextInt(100_000, 999_999),
                EMISION_CERTIFICADO);
    }

    public static List<ArchivoDeDocumento> unosArchivos() {
        return List.of(ArchivoMadre.unaReferencia(), ArchivoMadre.unaReferencia());
    }

    /** Solo presentó su identidad. */
    public static Conductor unConductorRecienRegistrado(UsuarioId usuarioId) {
        return Conductor.registrar(ConductorId.nuevo(), usuarioId, unaIdentidad(), unosArchivos(), RELOJ);
    }

    public static Conductor unConductorPendiente(ClaseLicencia... clases) {
        return unConductorPendienteCon(unaLicencia(clases));
    }

    public static Conductor unConductorPendienteCon(LicenciaConducirVO licencia) {
        Conductor conductor = unConductorRecienRegistrado(UsuarioId.nuevo());
        conductor.presentarLicencia(licencia, unosArchivos(), RELOJ);
        conductor.presentarCertificadoAntecedentes(unCertificado(), unosArchivos(), RELOJ);
        conductor.extraerEventos();
        return conductor;
    }

    /** Aprueba la última presentación de ese documento. */
    public static void aprobar(Conductor conductor, TipoDocumentoConductor tipo) {
        conductor.aprobarDocumento(tipo, switch (tipo) {
            case IDENTIDAD -> conductor.getHistorialIdentidad().ultima().orElseThrow().getId();
            case LICENCIA -> conductor.getHistorialLicencia().ultima().orElseThrow().getId();
            case ANTECEDENTES -> conductor.getHistorialCertificadoAntecedentes().ultima().orElseThrow().getId();
        }, REVISOR, RELOJ);
    }

    public static Conductor habilitado(Conductor pendiente) {
        for (TipoDocumentoConductor tipo : TipoDocumentoConductor.values()) {
            aprobar(pendiente, tipo);
        }
        pendiente.habilitar(HOY);
        pendiente.extraerEventos();
        return pendiente;
    }

    public static Conductor unConductorHabilitado(ClaseLicencia... clases) {
        return habilitado(unConductorPendiente(clases));
    }
}
