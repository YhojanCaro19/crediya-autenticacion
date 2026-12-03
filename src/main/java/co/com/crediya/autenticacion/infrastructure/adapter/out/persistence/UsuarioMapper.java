package co.com.crediya.autenticacion.infrastructure.adapter.out.persistence;

import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Usuario;

final class UsuarioMapper {

    private UsuarioMapper() {
    }

    static UsuarioEntity aEntidad(Usuario usuario) {
        return new UsuarioEntity(usuario.id(), usuario.nombres(), usuario.apellidos(),
                usuario.fechaNacimiento(), usuario.direccion(), usuario.telefono(),
                usuario.correoElectronico(), usuario.documentoIdentidad(), usuario.salarioBase(),
                usuario.clave(), usuario.rol().getId());
    }

    static Usuario aDominio(UsuarioEntity entidad) {
        return new Usuario(entidad.id(), entidad.nombres(), entidad.apellidos(),
                entidad.fechaNacimiento(), entidad.direccion(), entidad.telefono(),
                entidad.correoElectronico(), entidad.documentoIdentidad(), entidad.salarioBase(),
                entidad.clave(), Rol.desdeId(entidad.idRol()));
    }
}
