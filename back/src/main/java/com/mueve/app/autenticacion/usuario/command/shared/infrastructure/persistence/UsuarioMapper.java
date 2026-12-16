package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.autenticacion.shared.domain.vo.ApellidoUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.DocumentoIdentidadVO;
import com.mueve.app.autenticacion.shared.domain.vo.FechaNacimientoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.shared.domain.vo.NombreUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.TelefonoVO;
import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

/**
 * Traduce el modelo {@link Usuario} a/desde {@link UsuarioEntity}.
 *
 * <p>Es manual (no MapStruct) a propósito: el modelo se crea con fábricas y Value Objects validados,
 * y aquí queda explícito qué columna corresponde a cada VO.
 */
@Component
class UsuarioMapper {

    UsuarioEntity aEntidad(Usuario usuario) {
        return new UsuarioEntity(
                usuario.getId().valor(),
                usuario.getVersion(),
                usuario.getNombre().getValor(),
                usuario.getApellido().getValor(),
                usuario.getDocumentoIdentidad().getTipo().name(),
                usuario.getDocumentoIdentidad().getNumero(),
                usuario.getCorreoElectronico().getValor(),
                usuario.getTelefono().getValor(),
                usuario.getFechaNacimiento().getValor(),
                usuario.getCuentaGoogle().map(IdentificadorGoogleVO::getValor).orElse(null));
    }

    Usuario aModelo(UsuarioEntity entidad) {
        return Usuario.reconstituir(
                UsuarioId.of(entidad.getId()),
                entidad.getVersion(),
                NombreUsuarioVO.of(entidad.getNombre()),
                ApellidoUsuarioVO.of(entidad.getApellido()),
                DocumentoIdentidadVO.of(TipoDocumento.valueOf(entidad.getTipoDocumento()), entidad.getNumeroDocumento()),
                CorreoElectronicoVO.of(entidad.getCorreoElectronico()),
                TelefonoVO.of(entidad.getTelefono()),
                FechaNacimientoVO.of(entidad.getFechaNacimiento()),
                entidad.getCuentaGoogle() == null ? null : IdentificadorGoogleVO.of(entidad.getCuentaGoogle()));
    }
}
