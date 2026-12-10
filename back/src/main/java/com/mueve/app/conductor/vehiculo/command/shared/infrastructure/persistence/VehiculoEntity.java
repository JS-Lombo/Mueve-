package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un vehículo: fila de {@code conductor.vehiculo}.
 * El comportamiento pertenece al modelo de dominio {@code Vehiculo}.
 */
@Getter
@Entity
@Table(name = "vehiculo", schema = "conductor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VehiculoEntity extends EntidadEscrituraBase {

    @Column(name = "conductor_id", nullable = false, unique = true, updatable = false)
    private UUID conductorId;

    @Column(name = "placa", nullable = false, unique = true, length = 6, updatable = false)
    private String placa;

    @Column(name = "tipo", nullable = false, length = 20, updatable = false)
    private String tipo;

    @Column(name = "marca", nullable = false, length = 40)
    private String marca;

    @Column(name = "linea", nullable = false, length = 40)
    private String linea;

    @Column(name = "color", nullable = false, length = 30)
    private String color;

    @Column(name = "anio_modelo", nullable = false)
    private Integer anioModelo;

    @Column(name = "capacidad_carga_kg", nullable = false)
    private Integer capacidadCargaKg;

    @Column(name = "vencimiento_soat", nullable = false)
    private LocalDate vencimientoSoat;

    @Column(name = "vencimiento_revision_tecnico_mecanica", nullable = false)
    private LocalDate vencimientoRevisionTecnicoMecanica;

    @SuppressWarnings("java:S107")
    public VehiculoEntity(UUID id, Long version, UUID conductorId, String placa, String tipo, String marca,
                          String linea, String color, Integer anioModelo, Integer capacidadCargaKg,
                          LocalDate vencimientoSoat, LocalDate vencimientoRevisionTecnicoMecanica) {
        super(id, version);
        this.conductorId = conductorId;
        this.placa = placa;
        this.tipo = tipo;
        this.marca = marca;
        this.linea = linea;
        this.color = color;
        this.anioModelo = anioModelo;
        this.capacidadCargaKg = capacidadCargaKg;
        this.vencimientoSoat = vencimientoSoat;
        this.vencimientoRevisionTecnicoMecanica = vencimientoRevisionTecnicoMecanica;
    }
}
