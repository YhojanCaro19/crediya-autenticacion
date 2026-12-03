package co.com.crediya.autenticacion.infrastructure.adapter.out.persistence;

import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

/**
 * Adaptador de salida: implementa el puerto del dominio usando PostgreSQL (R2DBC).
 */
@Component
public class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(UsuarioPersistenceAdapter.class);

    private final UsuarioR2dbcRepository repository;

    public UsuarioPersistenceAdapter(UsuarioR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Usuario> guardar(Usuario usuario) {
        return repository.save(UsuarioMapper.aEntidad(usuario))
                .map(UsuarioMapper::aDominio)
                .doOnSuccess(guardado -> log.info("Usuario guardado en BD id={}", guardado.id()));
    }

    @Override
    public Mono<Boolean> existePorCorreo(String correo) {
        return repository.existsByCorreoElectronico(correo);
    }

    @Override
    public Mono<Boolean> existePorDocumento(String documento) {
        return repository.existsByDocumentoIdentidad(documento);
    }

    @Override
    public Mono<Usuario> buscarPorCorreo(String correo) {
        return repository.findByCorreoElectronico(correo).map(UsuarioMapper::aDominio);
    }

    @Override
    public Flux<Usuario> buscarPorCorreos(Collection<String> correos) {
        return repository.findByCorreoElectronicoIn(correos).map(UsuarioMapper::aDominio);
    }
}
