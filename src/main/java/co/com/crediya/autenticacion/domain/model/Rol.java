package co.com.crediya.autenticacion.domain.model;

import java.util.Arrays;

/**
 * Roles del sistema. El id corresponde a la tabla "roles" de la base de datos.
 */
public enum Rol {
    ADMIN(1),
    ASESOR(2),
    CLIENTE(3);

    private final int id;

    Rol(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static Rol desdeId(int id) {
        return Arrays.stream(values())
                .filter(rol -> rol.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Rol desconocido: " + id));
    }

    /** Un ADMIN puede crear cualquier rol; un ASESOR solo puede crear clientes. */
    public boolean puedeRegistrar(Rol rolNuevo) {
        return this == ADMIN || (this == ASESOR && rolNuevo == CLIENTE);
    }
}
