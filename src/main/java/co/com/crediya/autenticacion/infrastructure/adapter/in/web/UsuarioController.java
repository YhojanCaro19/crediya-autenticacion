package co.com.crediya.autenticacion.infrastructure.adapter.in.web;

import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.port.in.ConsultarUsuariosUseCase;
import co.com.crediya.autenticacion.domain.port.in.RegistrarUsuarioUseCase;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.ErrorResponse;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.RegistrarUsuarioRequest;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.UsuarioResponse;
import co.com.crediya.autenticacion.infrastructure.security.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Adaptador de entrada HTTP para usuarios.
 */
@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "HU-1 Registrar usuarios en el sistema")
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;
    private final ConsultarUsuariosUseCase consultarUsuariosUseCase;
    private final TransactionalOperator transaccion;

    public UsuarioController(RegistrarUsuarioUseCase registrarUsuarioUseCase,
                             ConsultarUsuariosUseCase consultarUsuariosUseCase,
                             TransactionalOperator transaccion) {
        this.registrarUsuarioUseCase = registrarUsuarioUseCase;
        this.consultarUsuariosUseCase = consultarUsuariosUseCase;
        this.transaccion = transaccion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un usuario", description = "Solo ADMIN o ASESOR. Un ASESOR solo crea CLIENTES.")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos invalidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Sin token o token invalido")
    @ApiResponse(responseCode = "403", description = "El rol no tiene permiso")
    @ApiResponse(responseCode = "409", description = "Correo o documento ya registrado")
    public Mono<UsuarioResponse> registrar(@RequestBody RegistrarUsuarioRequest request,
                                           @AuthenticationPrincipal UsuarioAutenticado solicitante) {
        log.info("Solicitud de registro de usuario por {} ({})", solicitante.correo(), solicitante.rol());
        Usuario usuario = new Usuario(null, request.nombres(), request.apellidos(), request.fechaNacimiento(),
                request.direccion(), request.telefono(), request.correoElectronico(),
                request.documentoIdentidad(), request.salarioBase(), request.clave(), request.rol());
        // Transaccion reactiva (equivalente a @Transactional): validar + guardar es atomico.
        return registrarUsuarioUseCase.registrar(usuario, solicitante.rol())
                .as(transaccion::transactional)
                .map(UsuarioResponse::desde)
                .doOnSuccess(creado -> log.info("Usuario registrado id={} correo={}", creado.id(),
                        creado.correoElectronico()))
                .doOnError(error -> log.warn("Registro de usuario fallido: {}", error.getMessage()));
    }

    @GetMapping
    @Operation(summary = "Consultar usuarios por correo",
            description = "Lo usa el microservicio SOLICITUDES para obtener nombre y salario (HU-4).")
    public Flux<UsuarioResponse> consultarPorCorreos(@RequestParam("correos") List<String> correos) {
        log.info("Consulta de {} usuarios por correo", correos.size());
        return consultarUsuariosUseCase.consultarPorCorreos(correos).map(UsuarioResponse::desde);
    }
}
