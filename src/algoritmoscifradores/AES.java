package algoritmoscifradores;


import java.security.GeneralSecurityException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class AES implements AlgoritmoCifradoBloques {
    private final Cipher cifrador;
    private final Cipher descifrador;

    // Constructor
    public AES(byte[] llave) {

        if (llave == null) {
            throw new IllegalArgumentException("La llave no puede ser null");
        }

        if (llave.length != 16 && llave.length != 24 && llave.length != 32) {
            throw new IllegalArgumentException(
                "La llave AES debe tener 16, 24 o 32 bytes"
            );
        }

        SecretKey llaveSecreta = new SecretKeySpec(llave, "AES");

        // Preparar los cifradores una sola vez por instancia.
        try {
            cifrador = Cipher.getInstance("AES/ECB/NoPadding");
            cifrador.init(Cipher.ENCRYPT_MODE, llaveSecreta);

            descifrador = Cipher.getInstance("AES/ECB/NoPadding");
            descifrador.init(Cipher.DECRYPT_MODE, llaveSecreta);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al inicializar AES", e);
        }
    }

    @Override
    public int obtenerTamanoBloque() {
        return 16;
    }

    private void validarBloque(byte[] bloque) {

        if (bloque == null || bloque.length != obtenerTamanoBloque()) {
            throw new IllegalArgumentException(
                "El bloque debe contener exactamente 16 bytes"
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
