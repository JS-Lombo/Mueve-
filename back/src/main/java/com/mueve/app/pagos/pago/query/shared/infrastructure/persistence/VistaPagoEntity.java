package com.mueve.app.pagos.pago.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Modelo de lectura (lado de consultas) de un pago asociado a un envío: tabla {@code pagos.vista_pago}
 * de la base de datos de LECTURA. Inmutable para la aplicación.
 */
@Getter
@Entity
@Immutable
@Table(name = "vista_pago", schema = "pagos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VistaPagoEntity extends EntidadLecturaBase {
}
