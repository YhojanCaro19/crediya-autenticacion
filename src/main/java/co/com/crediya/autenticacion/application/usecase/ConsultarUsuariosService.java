package co.com.crediya.autenticacion.application.usecase;

import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.port.in.ConsultarUsuariosUseCase;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Objects;

/**
 * Consulta usuarios por correo. La usa el microservicio SOLICITUDES (HU-4)
 * para obtener nombre y salario_base de cada solicitante.
 */
public class ConsultarUsuariosService implements ConsultarUsuariosUseCase {

    private final UsuarioRepositoryPort usuarioRepository;

    public ConsultarUsuariosService(UsuarioRepositoryPort usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public Flux<Usuario> consultarPorCorreos(List<String> correos) {
        if (correos == null || correos.isEmpty()) {
            return Flux.empty();
        }
        List<String> normalizados = correos.stream()
                .filter(Objects::nonNull)
                .map(correo -> correo.trim().toLowerCase())
                .distinct()
                .toList();
        return usuarioRepository.buscarPorCorreos(normalizados);
    }
}
