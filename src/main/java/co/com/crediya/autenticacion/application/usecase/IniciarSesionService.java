package co.com.crediya.autenticacion.application.usecase;

import co.com.crediya.autenticacion.domain.exception.CredencialesInvalidasException;
import co.com.crediya.autenticacion.domain.exception.ValidacionException;
import co.com.crediya.autenticacion.domain.model.Token;
import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.port.in.IniciarSesionUseCase;
import co.com.crediya.autenticacion.domain.port.out.CifradoClavePort;
import co.com.crediya.autenticacion.domain.port.out.GeneradorTokenPort;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;

/**
 * HU-3: inicio de sesion con correo y clave. Intentos ilimitados (no hay bloqueo).
 */
public class IniciarSesionService implements IniciarSesionUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final CifradoClavePort cifradoClave;
    private final GeneradorTokenPort generadorToken;

    public IniciarSesionService(UsuarioRepositoryPort usuarioRepository,
                                CifradoClavePort cifradoClave,
                                GeneradorTokenPort generadorToken) {
        this.usuarioRepository = usuarioRepository;
        this.cifradoClave = cifradoClave;
        this.generadorToken = generadorToken;
    }

    @Override
    public Mono<Token> iniciarSesion(String correo, String clave) {
        return Mono.fromRunnable(() -> validarEntrada(correo, clave))
                .then(Mono.defer(() -> usuarioRepository.buscarPorCorreo(correo.trim().toLowerCase())))
                .switchIfEmpty(Mono.error(new CredencialesInvalidasException()))
                .flatMap(usuario -> verificarClave(usuario, clave))
                .map(generadorToken::generar);
    }

    private void validarEntrada(String correo, String clave) {
        List<String> errores = new ArrayList<>();
        if (correo == null || correo.isBlank()) {
            errores.add("El campo correo_electronico es obligatorio");
        }
        if (clave == null || clave.isBlank()) {
            errores.add("El campo clave es obligatorio");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    private Mono<Usuario> verificarClave(Usuario usuario, String clave) {
        return Mono.fromCallable(() -> cifradoClave.coincide(clave, usuario.clave()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(coincide -> Boolean.TRUE.equals(coincide)
                        ? Mono.just(usuario)
                        : Mono.error(new CredencialesInvalidasException()));
    }
}
