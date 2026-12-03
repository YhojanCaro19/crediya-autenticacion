package co.com.crediya.autenticacion.domain.port.out;

import co.com.crediya.autenticacion.domain.model.Usuario;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface UsuarioRepositoryPort {

    Mono<Usuario> guardar(Usuario usuario);

    Mono<Boolean> existePorCorreo(String correo);

    Mono<Boolean> existePorDocumento(String documento);

    Mono<Usuario> buscarPorCorreo(String correo);

    Flux<Usuario> buscarPorCorreos(Collection<String> correos);
}
