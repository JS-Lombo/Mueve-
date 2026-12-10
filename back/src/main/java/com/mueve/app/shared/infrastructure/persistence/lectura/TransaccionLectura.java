package com.mueve.app.shared.infrastructure.persistence.lectura;

import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un query handler: transacción de solo lectura contra la base de datos de lectura.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Transactional(transactionManager = PersistenciaLecturaConfig.TRANSACTION_MANAGER, readOnly = true)
public @interface TransaccionLectura {
}
