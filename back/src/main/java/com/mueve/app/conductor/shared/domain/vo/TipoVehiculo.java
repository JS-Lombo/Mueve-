package com.mueve.app.conductor.shared.domain.vo;

import java.util.EnumSet;
import java.util.Set;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_1;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_3;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_4;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.C_1;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.C_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.C_3;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.E_1;

/**
 * Tipos de vehículo y las clases de licencia que permiten conducirlos. Las clases C y E también
 * habilitan los vehículos de la clase B (Ley 24.449, art. 16).
 */
public enum TipoVehiculo {

    MOTOCICLETA(EnumSet.of(A_1_1, A_1_2, A_1_3, A_1_4)),
    AUTO(EnumSet.of(B_1, B_2, C_1, C_2, C_3, E_1)),
    CAMIONETA(EnumSet.of(B_1, B_2, C_1, C_2, C_3, E_1)),
    CAMION(EnumSet.of(C_1, C_2, C_3, E_1));

    private final Set<ClaseLicencia> clasesPermitidas;

    TipoVehiculo(Set<ClaseLicencia> clasesPermitidas) {
        this.clasesPermitidas = clasesPermitidas;
    }

    public boolean admiteClase(ClaseLicencia clase) {
        return clasesPermitidas.contains(clase);
    }

    public boolean esMotocicleta() {
        return this == MOTOCICLETA;
    }
}
