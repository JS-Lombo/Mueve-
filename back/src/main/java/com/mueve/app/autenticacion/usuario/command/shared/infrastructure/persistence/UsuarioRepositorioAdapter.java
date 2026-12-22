package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.DocumentoIdentidadVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida: implementa el puerto {@link UsuarioRepositorio} con Spring Data JPA
 * sobre la base de datos de escritura.
 */
@Component
public class UsuarioRepositorioAdapter implements UsuarioRepositorio {

    private final UsuarioJpaRepository usuarioJpaRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioRepositorioAdapter(UsuarioJpaRepository usuarioJpaRepository, UsuarioMapper usuarioMapper) {
        this.usuarioJpaRepository = usuarioJpaRepository;
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    public void guardar(Usuario usuario) {
        usuarioJpaRepository.saveAndFlush(usuarioMapper.aEntidad(usuario));
    }

    @Override
    public Optional<Usuario> buscarPorId(UsuarioId id) {
        return usuarioJpaRepository.findById(id.valor()).map(usuarioMapper::aModelo);
    }

    @Override
    public Optional<Usuario> buscarPorCuentaGoogle(IdentificadorGoogleVO cuentaGoogle) {
        return usuarioJpaRepository.findByCuentaGoogle(cuentaGoogle.getValor()).map(usuarioMapper::aModelo);
    }

    @Override
    public boolean existeConCorreoElectronico(CorreoElectronicoVO correoElectronico) {
        return usuarioJpaRepository.existsByCorreoElectronico(correoElectronico.getValor());
    }

    @Override
    public boolean existeConDocumentoIdentidad(DocumentoIdentidadVO documentoIdentidad) {
        return usuarioJpaRepository.existsByTipoDocumentoAndNumeroDocumento(
                documentoIdentidad.getTipo().name(), documentoIdentidad.getNumero());
    }

    @Override
    public boolean existeConCuentaGoogle(IdentificadorGoogleVO cuentaGoogle) {
        return usuarioJpaRepository.existsByCuentaGoogle(cuentaGoogle.getValor());
    }
}
