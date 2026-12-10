/**
 * Agregado {@code UsuarioSistema} (un usuario del sistema con roles y permisos), organizado en vertical slices:
 * <ul>
 *   <li>{@code command.<caso_de_uso>}: un paquete por caso de uso de escritura (controlador, comando, handler).</li>
 *   <li>{@code command.shared}: dominio del agregado y adaptadores de escritura compartidos por los slices.</li>
 *   <li>{@code query.<consulta>}: un paquete por consulta (controlador, query, handler).</li>
 *   <li>{@code query.shared}: modelos y repositorios de lectura compartidos por las consultas.</li>
 * </ul>
 */
package com.mueve.app.autorizacion.usuariosistema;
