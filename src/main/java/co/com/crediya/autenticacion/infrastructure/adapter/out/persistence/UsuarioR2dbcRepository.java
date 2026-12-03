package co.com.crediya.autenticacion.infrastructure.adapter.out.persistence;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

/**
 * Repositorio reactivo de Spring Data (ORM: Spring Data R2DBC).
 */
public interface UsuarioR2dbcRepository extends ReactiveCrudRepository<UsuarioEntity, Long> {

    Mono<Boolean> existsByCorreoElectronico(String correoElectronico);

    Mono<Boolean> existsByDocumentoIdentidad(String documentoIdentidad);

    Mono<UsuarioEntity> findByCorreoElectronico(String correoElectronico);

    Flux<UsuarioEntity> findByCorreoElectronicoIn(Collection<String> correos);
}
