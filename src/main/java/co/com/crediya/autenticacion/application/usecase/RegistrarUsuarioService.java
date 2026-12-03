package co.com.crediya.autenticacion.application.usecase;

import co.com.crediya.autenticacion.domain.exception.AccesoDenegadoException;
import co.com.crediya.autenticacion.domain.exception.RecursoDuplicadoException;
import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.model.UsuarioValidador;
import co.com.crediya.autenticacion.domain.port.in.RegistrarUsuarioUseCase;
import co.com.crediya.autenticacion.domain.port.out.CifradoClavePort;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * HU-1: registra un usuario validando datos, correo y documento unicos.
 */
public class RegistrarUsuarioService implements RegistrarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final CifradoClavePort cifradoClave;

    public RegistrarUsuarioService(UsuarioRepositoryPort usuarioRepository, CifradoClavePort cifradoClave) {
        this.usuarioRepository = usuarioRepository;
        this.cifradoClave = cifradoClave;
    }

    @Override
    public Mono<Usuario> registrar(Usuario usuario, Rol rolSolicitante) {
        return Mono.fromCallable(() -> prepararUsuario(usuario, rolSolicitante))
                .flatMap(this::validarCorreoUnico)
                .flatMap(this::validarDocumentoUnico)
                .flatMap(this::cifrarClave)
                .flatMap(usuarioRepository::guardar);
    }

    private Usuario prepararUsuario(Usuario usuario, Rol rolSolicitante) {
        Usuario normalizado = usuario.conCorreoNormalizado();
        if (normalizado.rol() == null) {
            normalizado = normalizado.conRol(Rol.CLIENTE);
        }
        UsuarioValidador.validar(normalizado);
        if (rolSolicitante == null || !rolSolicitante.puedeRegistrar(normalizado.rol())) {
            throw new AccesoDenegadoException("Su rol no tiene permiso para registrar usuarios con rol "
                    + normalizado.rol());
        }
        return normalizado;
    }

    private Mono<Usuario> validarCorreoUnico(Usuario usuario) {
        return usuarioRepository.existePorCorreo(usuario.correoElectronico())
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.error(new RecursoDuplicadoException("El correo_electronico ya esta registrado"))
                        : Mono.just(usuario));
    }

    private Mono<Usuario> validarDocumentoUnico(Usuario usuario) {
        return usuarioRepository.existePorDocumento(usuario.documentoIdentidad())
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.error(new RecursoDuplicadoException("El documento_identidad ya esta registrado"))
                        : Mono.just(usuario));
    }

    private Mono<Usuario> cifrarClave(Usuario usuario) {
        // BCrypt es bloqueante (CPU), por eso se ejecuta fuera del event-loop.
        return Mono.fromCallable(() -> usuario.conClave(cifradoClave.cifrar(usuario.clave())))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
