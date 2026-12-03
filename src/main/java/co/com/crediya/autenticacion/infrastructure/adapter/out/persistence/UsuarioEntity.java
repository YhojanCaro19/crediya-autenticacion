package co.com.crediya.autenticacion.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table("usuarios")
public record UsuarioEntity(
        @Id Long id,
        String nombres,
        String apellidos,
        @Column("fecha_nacimiento") LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        @Column("correo_electronico") String correoElectronico,
        @Column("documento_identidad") String documentoIdentidad,
        @Column("salario_base") BigDecimal salarioBase,
        String clave,
        @Column("id_rol") Integer idRol) {
}
