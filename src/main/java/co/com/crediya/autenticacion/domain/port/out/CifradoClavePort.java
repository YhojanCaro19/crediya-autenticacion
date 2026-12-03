package co.com.crediya.autenticacion.domain.port.out;

public interface CifradoClavePort {

    String cifrar(String clavePlana);

    boolean coincide(String clavePlana, String claveCifrada);
}
