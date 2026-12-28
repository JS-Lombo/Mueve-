package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Fila de {@code conductor.archivo_conductor}: referencia a la foto o el PDF de una presentación. El contenido está en
 * el almacén de archivos.
 */
@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class ArchivoConductorEmbeddable {

    @Column(name = "clave", nullable = false, length = 100)
    private String clave;

    @Column(name = "presentacion_id", nullable = false)
    private UUID presentacionId;

    /** Posición dentro de la presentación, desde 0 (frente y dorso). */
    @Column(name = "orden", nullable = false)
    private int orden;

    @Column(name = "tipo", nullable = false, length = 10)
    private String tipo;

    @Column(name = "tamano", nullable = false)
    private long tamano;

    @Column(name = "huella", nullable = false, length = 64)
    private String huella;

    ArchivoConductorEmbeddable(String clave, UUID presentacionId, int orden, String tipo, long tamano, String huella) {
        this.clave = clave;
        this.presentacionId = presentacionId;
        this.orden = orden;
        this.tipo = tipo;
        this.tamano = tamano;
        this.huella = huella;
    }
}
