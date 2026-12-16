package com.mueve.app.autorizacion.usuariosistema.command.otorgaraccesoinicial;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.rol.command.shared.domain.exception.RolInicialNoConfiguradoException;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Caso de uso: dar acceso a quien se acaba de registrar. Asigna el rol que corresponde a su perfil
 * (CLIENTE o CONDUCTOR); si la persona ya tenía cuenta (por ejemplo, un cliente que se hace conductor),
 * le agrega el rol en lugar de crear otra.
 *
 * <p>Se ejecuta dentro de la transacción del registro: si falla, la persona tampoco queda registrada.
 */
@Service
public class OtorgarAccesoInicialHandler {

    private final RolRepositorio rolRepositorio;
    private final UsuarioSistemaRepositorio usuarioSistemaRepositorio;

    public OtorgarAccesoInicialHandler(RolRepositorio rolRepositorio,
                                       UsuarioSistemaRepositorio usuarioSistemaRepositorio) {
        this.rolRepositorio = rolRepositorio;
        this.usuarioSistemaRepositorio = usuarioSistemaRepositorio;
    }

    @EventListener
    @TransaccionEscritura
    public void otorgarAccesoInicial(PersonaRegistrada personaRegistrada) {
        NombreRolVO nombreRol = NombreRolVO.of(personaRegistrada.perfil().nombreDeRol());
        Rol rolInicial = rolRepositorio.buscarPorNombre(nombreRol)
                .orElseThrow(() -> new RolInicialNoConfiguradoException(nombreRol));

        UsuarioSistema cuenta = usuarioSistemaRepositorio.buscarPorUsuarioId(personaRegistrada.usuarioId())
                .orElse(null);
        if (cuenta == null) {
            cuenta = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), personaRegistrada.usuarioId(),
                    Set.of(rolInicial.getId()));
        } else {
            cuenta.asignarRol(rolInicial.getId());
        }
        usuarioSistemaRepositorio.guardar(cuenta);
    }
}
