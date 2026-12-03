package co.com.crediya.autenticacion.domain.port.in;

import co.com.crediya.autenticacion.domain.model.Token;
import reactor.core.publisher.Mono;

public interface IniciarSesionUseCase {

    Mono<Token> iniciarSesion(String correo, String clave);
}
