package co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto;

import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Respuesta sin la clave: nunca se devuelve la contrasena. */
public record UsuarioResponse(
        Long id,
        String nombres,
        String apellidos,
        LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        String correoElectronico,
        String documentoIdentidad,
        BigDecimal salarioBase,
        Rol rol) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.id(), usuario.nombres(), usuario.apellidos(),
                usuario.fechaNacimiento(), usuario.direccion(), usuario.telefono(),
                usuario.correoElectronico(), usuario.documentoIdentidad(), usuario.salarioBase(), usuario.rol());
    }
}
