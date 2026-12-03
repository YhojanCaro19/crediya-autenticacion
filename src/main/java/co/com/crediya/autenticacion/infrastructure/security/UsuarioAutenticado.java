package co.com.crediya.autenticacion.infrastructure.security;

import co.com.crediya.autenticacion.domain.model.Rol;

/**
 * Datos del usuario que viene dentro del token JWT.
 */
public record UsuarioAutenticado(String correo, String documento, Rol rol) {
}
