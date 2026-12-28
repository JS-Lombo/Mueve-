package com.mueve.app.autorizacion.shared.infrastructure.acceso;

import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.assertj.core.api.Assertions.assertThat;

class CacheDeAccesosTest {

    private final ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager(CacheDeAccesos.NOMBRE);
    private final CacheDeAccesos cacheDeAccesos = new CacheDeAccesos(cacheManager);
    private final Cache cache = cacheManager.getCache(CacheDeAccesos.NOMBRE);

    @AfterEach
    void limpiarTransaccion() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void sinTransaccionInvalidaEnElActo() {
        UsuarioId ana = UsuarioId.nuevo();
        UsuarioId luis = UsuarioId.nuevo();
        cache.put(ana, "acceso de Ana");
        cache.put(luis, "acceso de Luis");

        cacheDeAccesos.invalidar(ana);

        assertThat(cache.get(ana)).isNull();
        assertThat(cache.get(luis)).isNotNull();

        cacheDeAccesos.invalidarTodos();

        assertThat(cache.get(luis)).isNull();
    }

    @Test
    void conTransaccionInvalidaRecienAlConfirmarla() {
        UsuarioId ana = UsuarioId.nuevo();
        cache.put(ana, "acceso de Ana");
        TransactionSynchronizationManager.initSynchronization();

        cacheDeAccesos.invalidar(ana);

        assertThat(cache.get(ana)).isNotNull();
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        assertThat(cache.get(ana)).isNull();
    }
}
