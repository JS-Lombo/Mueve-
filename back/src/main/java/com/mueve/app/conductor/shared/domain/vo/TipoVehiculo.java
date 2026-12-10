package com.mueve.app.conductor.shared.domain.vo;

import java.util.EnumSet;
import java.util.Set;

import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.A1;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.A2;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B1;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B2;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B3;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.C1;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.C2;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.C3;

/**
 * Tipos de vehículo y las categorías de licencia que permiten conducirlos.
 */
public enum TipoVehiculo {

    MOTOCICLETA(EnumSet.of(A1, A2)),
    CARRO(EnumSet.of(B1, C1)),
    CAMIONETA(EnumSet.of(B1, C1)),
    CAMION(EnumSet.of(B2, B3, C2, C3));

    private final Set<CategoriaLicencia> categoriasPermitidas;

    TipoVehiculo(Set<CategoriaLicencia> categoriasPermitidas) {
        this.categoriasPermitidas = categoriasPermitidas;
    }

    public boolean admiteCategoria(CategoriaLicencia categoria) {
        return categoriasPermitidas.contains(categoria);
    }

    public boolean esMotocicleta() {
        return this == MOTOCICLETA;
    }
}
