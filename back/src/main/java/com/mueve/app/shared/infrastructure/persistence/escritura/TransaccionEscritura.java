package com.mueve.app.shared.infrastructure.persistence.escritura;

import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un caso de uso (command handler) que escribe en la base de datos de escritura.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Transactional(transactionManager = PersistenciaEscrituraConfig.TRANSACTION_MANAGER)
public @interface TransaccionEscritura {
}
