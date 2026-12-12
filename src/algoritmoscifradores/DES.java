package algoritmoscifradores;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class DES implements AlgoritmoCifradoBloques {

    private SecretKey llave;

    public DES(byte[] llave) {

        if (llave == null) {
            throw new IllegalArgumentException("La llave no puede ser null");
        }
    
        if (llave.length != 8) {
            throw new IllegalArgumentException(
                "La llave DES debe tener exactamente 8 bytes"
            );
        }
    
        this.llave = new SecretKeySpec(llave, "DES");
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
            Cipher cipher = Cipher.getInstance("DES/ECB/NoPadding");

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
            Cipher cipher = Cipher.getInstance("DES/ECB/NoPadding");

            cipher.init(Cipher.DECRYPT_MODE, llave);

            return cipher.doFinal(bloque);

        } catch (Exception e) {
            throw new IllegalStateException("Error al descifrar el bloque", e);
        }
    }

}