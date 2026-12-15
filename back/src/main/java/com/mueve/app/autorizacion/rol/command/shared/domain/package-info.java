/**
 * Dominio del agregado {@code Rol} (un conjunto con nombre de permisos).
 *
 * <p>Aquí viven el modelo con su comportamiento ({@code Rol}), sus eventos de dominio y el puerto de salida
 * {@code RolRepositorio}. Este paquete no puede depender de Spring, JPA ni de ningún paquete
 * {@code infrastructure} (lo verifica {@code ArquitecturaTest}).
 */
package com.mueve.app.autorizacion.rol.command.shared.domain;
