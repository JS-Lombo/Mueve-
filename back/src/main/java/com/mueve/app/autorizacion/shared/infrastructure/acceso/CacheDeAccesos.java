package com.mueve.app.autorizacion.shared.infrastructure.acceso;

import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

/**
 * Caché en memoria del acceso de cada persona (si su cuenta puede operar y sus permisos efectivos), para no ir a
 * la base de datos en cada request.
 *
 * <p>Se invalida cuando cambia lo que la alimenta: la cuenta de una persona (su entrada) o un rol (todas, porque
 * un rol lo comparten muchas personas). Si hay una transacción en curso, la invalidación espera a que se
 * confirme: invalidar antes dejaría que otro request vuelva a cargar el valor viejo.
 *
 * <p>La caché es local a cada instancia: con varias instancias, las demás se enteran recién cuando vence la
 * entrada ({@code spring.cache.caffeine.spec}). Para invalidar en todas a la vez hace falta una caché compartida
 * (Redis) o avisar por un bus de eventos.
 */
@Component
public class CacheDeAccesos {

    /** Nombre de la caché, el mismo que en {@code spring.cache.cache-names}. */
    public static final String NOMBRE = "accesos";

    private final CacheManager cacheManager;

    public CacheDeAccesos(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    /** Olvida el acceso de una persona. */
    public void invalidar(UsuarioId usuarioId) {
        alConfirmar(() -> cache().ifPresent(cache -> cache.evict(usuarioId)));
    }

    /** Olvida el acceso de todas las personas. */
    public void invalidarTodos() {
        alConfirmar(() -> cache().ifPresent(Cache::clear));
    }

    private Optional<Cache> cache() {
        return Optional.ofNullable(cacheManager.getCache(NOMBRE));
    }

    private static void alConfirmar(Runnable invalidacion) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            invalidacion.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                invalidacion.run();
            }
        });
    }
}
