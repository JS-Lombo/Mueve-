package com.mueve.app.conductor.vehiculo.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.UUID;

/**
 * Modelo de lectura (lado de consultas) de un vehículo: tabla {@code conductor.vista_vehiculo}
 * de la base de datos de LECTURA. Inmutable para la aplicación.
 */
@Getter
@Entity
@Immutable
@Table(name = "vista_vehiculo", schema = "conductor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VistaVehiculoEntity extends EntidadLecturaBase {

    @Column(name = "conductor_id", nullable = false)
    private UUID conductorId;

    @Column(name = "patente", nullable = false, length = 7)
    private String patente;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;
}
