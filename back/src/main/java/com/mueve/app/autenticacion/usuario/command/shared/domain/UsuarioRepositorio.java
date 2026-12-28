package com.mueve.app.autenticacion.usuario.command.shared.domain;

import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.DocumentoIdentidadVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.util.Optional;

/**
 * Puerto de salida: persistencia del agregado {@link Usuario}.
 * Lo implementa un adaptador de infraestructura; el dominio no sabe que existe JPA.
 */
public interface UsuarioRepositorio {

    void guardar(Usuario usuario);

    Optional<Usuario> buscarPorId(UsuarioId id);

    Optional<Usuario> buscarPorCuentaGoogle(IdentificadorGoogleVO cuentaGoogle);

    boolean existeConCorreoElectronico(CorreoElectronicoVO correoElectronico);

    boolean existeConDocumentoIdentidad(DocumentoIdentidadVO documentoIdentidad);

    boolean existeConCuentaGoogle(IdentificadorGoogleVO cuentaGoogle);
}
