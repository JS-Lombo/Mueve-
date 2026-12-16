package com.mueve.app.shared.infrastructure.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Adaptador de {@link PublicadorDeEventos} con los eventos de aplicación de Spring: los
 * {@code @EventListener} se ejecutan en el mismo hilo y la misma transacción.
 */
@Component
public class PublicadorDeEventosSpring implements PublicadorDeEventos {

    private final ApplicationEventPublisher publicadorDeSpring;

    public PublicadorDeEventosSpring(ApplicationEventPublisher publicadorDeSpring) {
        this.publicadorDeSpring = publicadorDeSpring;
    }

    @Override
    public void publicar(EventoDeDominio evento) {
        publicadorDeSpring.publishEvent(evento);
    }
}
