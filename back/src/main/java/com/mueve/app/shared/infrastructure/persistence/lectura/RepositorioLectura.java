package com.mueve.app.shared.infrastructure.persistence.lectura;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Contrato base de los repositorios Spring Data del lado de CONSULTAS.
 *
 * <p>Solo expone operaciones de lectura (segregación de interfaces): un query handler
 * no puede modificar datos ni por error. Todo repositorio que extienda esta interfaz queda
 * enlazado a la base de datos de lectura (ver {@link PersistenciaLecturaConfig}).
 */
@NoRepositoryBean
public interface RepositorioLectura<T, ID> extends Repository<T, ID> {

    Optional<T> findById(ID id);

    boolean existsById(ID id);

    List<T> findAll();

    Page<T> findAll(Pageable paginacion);

    long count();
}
