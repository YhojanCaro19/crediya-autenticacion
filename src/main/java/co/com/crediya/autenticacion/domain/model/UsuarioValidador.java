package co.com.crediya.autenticacion.domain.model;

import co.com.crediya.autenticacion.domain.exception.ValidacionException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reglas de negocio de la HU-1 para validar los datos de un usuario.
 */
public final class UsuarioValidador {

    public static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    public static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\+?[0-9]{7,15}$");
    private static final Pattern PATRON_DOCUMENTO = Pattern.compile("^[0-9A-Za-z]{5,20}$");
    private static final int LONGITUD_MINIMA_CLAVE = 8;

    private UsuarioValidador() {
    }

    public static void validar(Usuario usuario) {
        List<String> errores = new ArrayList<>();

        validarObligatorio(usuario.nombres(), "nombres", errores);
        validarObligatorio(usuario.apellidos(), "apellidos", errores);
        validarObligatorio(usuario.correoElectronico(), "correo_electronico", errores);
        validarObligatorio(usuario.documentoIdentidad(), "documento_identidad", errores);
        validarObligatorio(usuario.clave(), "clave", errores);

        if (usuario.salarioBase() == null) {
            errores.add("El campo salario_base es obligatorio");
        } else if (usuario.salarioBase().compareTo(SALARIO_MINIMO) < 0
                || usuario.salarioBase().compareTo(SALARIO_MAXIMO) > 0) {
            errores.add("El campo salario_base debe estar entre 0 y 15000000");
        }

        if (tieneTexto(usuario.correoElectronico())
                && !PATRON_CORREO.matcher(usuario.correoElectronico().trim()).matches()) {
            errores.add("El campo correo_electronico no tiene un formato valido");
        }
        if (tieneTexto(usuario.telefono()) && !PATRON_TELEFONO.matcher(usuario.telefono()).matches()) {
            errores.add("El campo telefono debe tener entre 7 y 15 digitos");
        }
        if (tieneTexto(usuario.documentoIdentidad())
                && !PATRON_DOCUMENTO.matcher(usuario.documentoIdentidad()).matches()) {
            errores.add("El campo documento_identidad debe tener entre 5 y 20 caracteres alfanumericos");
        }
        if (tieneTexto(usuario.clave()) && usuario.clave().length() < LONGITUD_MINIMA_CLAVE) {
            errores.add("El campo clave debe tener minimo " + LONGITUD_MINIMA_CLAVE + " caracteres");
        }
        if (usuario.fechaNacimiento() != null && usuario.fechaNacimiento().isAfter(LocalDate.now())) {
            errores.add("El campo fecha_nacimiento no puede ser una fecha futura");
        }

        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    private static void validarObligatorio(String valor, String campo, List<String> errores) {
        if (!tieneTexto(valor)) {
            errores.add("El campo " + campo + " es obligatorio");
        }
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
