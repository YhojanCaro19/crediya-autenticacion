package co.com.crediya.autenticacion.domain.port.in;

import co.com.crediya.autenticacion.domain.model.Usuario;
import reactor.core.publisher.Flux;

import java.util.List;

public interface ConsultarUsuariosUseCase {

    Flux<Usuario> consultarPorCorreos(List<String> correos);
}
