package co.com.crediya.autenticacion.domain.port.in;

import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Usuario;
import reactor.core.publisher.Mono;

public interface RegistrarUsuarioUseCase {

    Mono<Usuario> registrar(Usuario usuario, Rol rolSolicitante);
}
