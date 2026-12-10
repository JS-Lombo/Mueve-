package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConduccionVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Object Mother de conductores. El número de licencia es único en cada llamada.
 */
public final class ConductorMadre {

    public static final LocalDate VENCIMIENTO_LICENCIA = LocalDate.of(2030, 6, 30);

    private ConductorMadre() {
    }

    public static LicenciaConduccionVO unaLicencia(CategoriaLicencia... categorias) {
        long numero = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
        Set<CategoriaLicencia> conjunto = EnumSet.noneOf(CategoriaLicencia.class);
        conjunto.addAll(Set.of(categorias));
        return LicenciaConduccionVO.of(String.valueOf(numero), conjunto, VENCIMIENTO_LICENCIA);
    }

    public static Conductor unConductorPendiente(CategoriaLicencia... categorias) {
        return Conductor.registrar(ConductorId.nuevo(), UsuarioId.nuevo(), unaLicencia(categorias));
    }

    public static Conductor unConductorHabilitado(CategoriaLicencia... categorias) {
        Conductor conductor = unConductorPendiente(categorias);
        conductor.aprobar();
        conductor.extraerEventos();
        return conductor;
    }
}
