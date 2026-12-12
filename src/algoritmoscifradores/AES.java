
package algoritmoscifradores;


    // Implementacion de Hill
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class AES implements AlgoritmoCifradoBloques {
    private SecretKey llave;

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

        this.llave = new SecretKeySpec(llave, "AES");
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
            Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");

            cipher.init(Cipher.ENCRYPT_MODE, llave);

            return cipher.doFinal(bloque);

        } catch (Exception e) {
            throw new IllegalStateException("Error al cifrar el bloque", e);
        }
    }

    @Override
    public byte[] descifrarBloque(byte[] bloque) {

        validarBloque(bloque);

        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");

            cipher.init(Cipher.DECRYPT_MODE, llave);

            return cipher.doFinal(bloque);

        } catch (Exception e) {
            throw new IllegalStateException("Error al descifrar el bloque", e);
        }
    }
            
}
