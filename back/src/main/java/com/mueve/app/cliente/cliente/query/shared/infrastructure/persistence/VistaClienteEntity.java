package com.mueve.app.cliente.cliente.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Modelo de lectura (lado de consultas) de un cliente que solicita envíos: tabla {@code cliente.vista_cliente}
 * de la base de datos de LECTURA. Inmutable para la aplicación.
 */
@Getter
@Entity
@Immutable
@Table(name = "vista_cliente", schema = "cliente")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VistaClienteEntity extends EntidadLecturaBase {
}
