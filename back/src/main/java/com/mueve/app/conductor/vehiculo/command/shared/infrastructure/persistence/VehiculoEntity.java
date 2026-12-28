package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un vehículo: fila de {@code conductor.vehiculo} y sus documentos
 * presentados.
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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "documento_vehiculo", schema = "conductor",
            joinColumns = @JoinColumn(name = "vehiculo_id"))
    private Set<DocumentoVehiculoEmbeddable> documentos = new HashSet<>();

    @SuppressWarnings("java:S107") // una fila con muchas columnas: la construye solo el mapper
    VehiculoEntity(UUID id, Long version, UUID conductorId, String patente, String tipo, String marca,
                   String linea, String color, Integer anioModelo, Integer capacidadCargaKg,
                   Set<DocumentoVehiculoEmbeddable> documentos) {
        super(id, version);
        this.conductorId = conductorId;
        this.patente = patente;
        this.tipo = tipo;
        this.marca = marca;
        this.linea = linea;
        this.color = color;
        this.anioModelo = anioModelo;
        this.capacidadCargaKg = capacidadCargaKg;
        this.documentos = documentos;
    }
}
