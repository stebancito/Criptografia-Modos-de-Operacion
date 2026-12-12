package algoritmoscifradores;
import java.security.GeneralSecurityException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class DES implements AlgoritmoCifradoBloques {

    private final Cipher cifrador;
    private final Cipher descifrador;

    public DES(byte[] llave) {

        if (llave == null) {
            throw new IllegalArgumentException("La llave no puede ser null");
        }
    
        if (llave.length != 8) {
            throw new IllegalArgumentException(
                "La llave DES debe tener exactamente 8 bytes"
            );
        }
    
        SecretKey llaveSecreta = new SecretKeySpec(llave, "DES");

        // Preparar los cifradores una sola vez por instancia.
        try {
            cifrador = Cipher.getInstance("DES/ECB/NoPadding");
            cifrador.init(Cipher.ENCRYPT_MODE, llaveSecreta);

            descifrador = Cipher.getInstance("DES/ECB/NoPadding");
            descifrador.init(Cipher.DECRYPT_MODE, llaveSecreta);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al inicializar DES", e);
        }
    }

    @Override
    public int obtenerTamanoBloque() {
        return 8;
    }

    private void validarBloque(byte[] bloque) {

        if (bloque == null || bloque.length != obtenerTamanoBloque()) {
            throw new IllegalArgumentException(
                "El bloque debe contener exactamente 8 bytes"
            );
        }
    }

    @Override
    public byte[] cifrarBloque(byte[] bloque) {

        validarBloque(bloque);

        try {
            return cifrador.doFinal(bloque);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al cifrar el bloque", e);
        }
    }

    @Override
    public byte[] descifrarBloque(byte[] bloque) {

        validarBloque(bloque);

        try {
            return descifrador.doFinal(bloque);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al descifrar el bloque", e);
        }
    }

}
