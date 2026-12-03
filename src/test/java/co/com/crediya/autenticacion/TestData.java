package co.com.crediya.autenticacion;

import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class TestData {

    private TestData() {
    }

    public static Usuario usuarioValido() {
        return new Usuario(null, "Juan", "Perez", LocalDate.of(1995, 4, 20), "Calle 10", "3001234567",
                "Juan.Perez@Correo.com", "1037654321", new BigDecimal("3500000"), "ClaveSegura1*", Rol.CLIENTE);
    }

    public static Usuario usuarioGuardado() {
        return new Usuario(1L, "Juan", "Perez", LocalDate.of(1995, 4, 20), "Calle 10", "3001234567",
                "juan.perez@correo.com", "1037654321", new BigDecimal("3500000"), "$2a$hash", Rol.CLIENTE);
    }
}
