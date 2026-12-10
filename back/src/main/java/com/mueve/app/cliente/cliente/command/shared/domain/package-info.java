/**
 * Dominio del agregado {@code Cliente} (un cliente que solicita envíos).
 *
 * <p>Aquí viven el modelo con su comportamiento ({@code Cliente}), sus Value Objects, eventos de dominio
 * y los puertos de salida (por ejemplo {@code ClienteRepositorio}). Este paquete no puede depender de
 * Spring, JPA ni de ningún paquete {@code infrastructure} (lo verifica {@code ArquitecturaTest}).
 */
package com.mueve.app.cliente.cliente.command.shared.domain;
