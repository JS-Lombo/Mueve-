package com.mueve.app.shared.infrastructure.persistence.escritura;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Contrato base de los repositorios Spring Data del lado de COMANDOS.
 *
 * <p>Todo repositorio que extienda esta interfaz queda enlazado automáticamente a la base de datos
 * de escritura (ver {@link PersistenciaEscrituraConfig}).
 */
@NoRepositoryBean
public interface RepositorioEscritura<T, ID> extends JpaRepository<T, ID> {
}
