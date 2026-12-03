package co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto;

import co.com.crediya.autenticacion.domain.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Datos para registrar un usuario")
public record RegistrarUsuarioRequest(
        @Schema(example = "Juan Carlos") String nombres,
        @Schema(example = "Perez Gomez") String apellidos,
        @Schema(example = "1995-04-20") LocalDate fechaNacimiento,
        @Schema(example = "Calle 10 # 20-30, Medellin") String direccion,
        @Schema(example = "3001234567") String telefono,
        @Schema(example = "juan.perez@correo.com") String correoElectronico,
        @Schema(example = "1037654321") String documentoIdentidad,
        @Schema(example = "3500000") BigDecimal salarioBase,
        @Schema(example = "ClaveSegura1*") String clave,
        @Schema(example = "CLIENTE", description = "ADMIN, ASESOR o CLIENTE. Por defecto CLIENTE") Rol rol) {
}
