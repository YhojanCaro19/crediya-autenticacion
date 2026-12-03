package co.com.crediya.autenticacion.infrastructure.config;

import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.port.out.CifradoClavePort;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

/**
 * Crea el primer ADMIN si no existe; sin el no habria quien registre usuarios (el registro exige token).
 * Correo y clave vienen de variables de entorno.
 */
@Configuration
public class AdminInicialConfig {

    private static final Logger log = LoggerFactory.getLogger(AdminInicialConfig.class);
    private static final String DOCUMENTO_ADMIN = "1000000000";

    @Bean
    public ApplicationRunner crearAdminInicial(UsuarioRepositoryPort repository, CifradoClavePort cifrado,
                                               @Value("${seguridad.admin-inicial.correo}") String correo,
                                               @Value("${seguridad.admin-inicial.clave}") String clave) {
        return args -> repository.existePorCorreo(correo)
                .filter(existe -> !existe)
                .flatMap(noExiste -> repository.guardar(new Usuario(null, "Administrador", "CrediYa", null,
                        null, null, correo, DOCUMENTO_ADMIN, BigDecimal.ZERO, cifrado.cifrar(clave), Rol.ADMIN)))
                .doOnNext(admin -> log.info("Administrador inicial creado: {}", admin.correoElectronico()))
                .onErrorResume(e -> {
                    log.error("No se pudo crear el administrador inicial: {}", e.getMessage());
                    return Mono.empty();
                })
                .block();
    }
}
