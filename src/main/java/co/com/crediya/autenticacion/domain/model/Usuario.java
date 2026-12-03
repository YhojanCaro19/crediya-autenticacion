package co.com.crediya.autenticacion.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad de dominio. No depende de ningun framework (arquitectura hexagonal).
 */
public record Usuario(
        Long id,
        String nombres,
        String apellidos,
        LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        String correoElectronico,
        String documentoIdentidad,
        BigDecimal salarioBase,
        String clave,
        Rol rol) {

    public Usuario conClave(String nuevaClave) {
        return new Usuario(id, nombres, apellidos, fechaNacimiento, direccion, telefono,
                correoElectronico, documentoIdentidad, salarioBase, nuevaClave, rol);
    }

    public Usuario conRol(Rol nuevoRol) {
        return new Usuario(id, nombres, apellidos, fechaNacimiento, direccion, telefono,
                correoElectronico, documentoIdentidad, salarioBase, clave, nuevoRol);
    }

    public Usuario conCorreoNormalizado() {
        String correo = correoElectronico == null ? null : correoElectronico.trim().toLowerCase();
        return new Usuario(id, nombres, apellidos, fechaNacimiento, direccion, telefono,
                correo, documentoIdentidad, salarioBase, clave, rol);
    }

    public String nombreCompleto() {
        return nombres + " " + apellidos;
    }
}
