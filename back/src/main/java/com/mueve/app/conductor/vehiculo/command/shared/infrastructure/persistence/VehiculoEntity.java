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

    @Column(name = "patente", nullable = false, unique = true, length = 7, updatable = false)
    private String patente;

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

    @Column(name = "aseguradora", nullable = false, length = 80)
    private String aseguradora;

    @Column(name = "numero_poliza_seguro", nullable = false, length = 30)
    private String numeroPolizaSeguro;

    @Column(name = "vencimiento_seguro", nullable = false)
    private LocalDate vencimientoSeguro;

    @Column(name = "tipo_revision_tecnica", nullable = false, length = 3)
    private String tipoRevisionTecnica;

    @Column(name = "vencimiento_revision_tecnica", nullable = false)
    private LocalDate vencimientoRevisionTecnica;

    @Column(name = "numero_cedula", nullable = false, length = 12)
    private String numeroCedula;

    @Column(name = "conductor_es_titular", nullable = false)
    private boolean conductorEsTitular;

    @SuppressWarnings("java:S107") // una fila con muchas columnas: la construye solo el mapper
    VehiculoEntity(UUID id, Long version, UUID conductorId, String patente, String tipo, String marca,
                   String linea, String color, Integer anioModelo, Integer capacidadCargaKg,
                   String aseguradora, String numeroPolizaSeguro, LocalDate vencimientoSeguro,
                   String tipoRevisionTecnica, LocalDate vencimientoRevisionTecnica,
                   String numeroCedula, boolean conductorEsTitular) {
        super(id, version);
        this.conductorId = conductorId;
        this.patente = patente;
        this.tipo = tipo;
        this.marca = marca;
        this.linea = linea;
        this.color = color;
        this.anioModelo = anioModelo;
        this.capacidadCargaKg = capacidadCargaKg;
        this.aseguradora = aseguradora;
        this.numeroPolizaSeguro = numeroPolizaSeguro;
        this.vencimientoSeguro = vencimientoSeguro;
        this.tipoRevisionTecnica = tipoRevisionTecnica;
        this.vencimientoRevisionTecnica = vencimientoRevisionTecnica;
        this.numeroCedula = numeroCedula;
        this.conductorEsTitular = conductorEsTitular;
    }
}
