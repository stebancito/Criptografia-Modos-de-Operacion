package algoritmoscifradores;

import javax.crypto.KeyGenerator;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

public class GeneradorLlaves {

    private static final SecureRandom secureRandom = new SecureRandom();

    public static byte[] generarLlaveAES(int bits) {

        if (bits != 128 && bits != 192 && bits != 256) {
            throw new IllegalArgumentException(
                "AES solamente admite llaves de 128, 192 o 256 bits"
            );
        }

        try {
            KeyGenerator generador = KeyGenerator.getInstance("AES");
    
            generador.init(bits, secureRandom);
    
            return generador.generateKey().getEncoded();
    
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al generar llave AES", e);
        }
    }

    public static byte[] generarLlaveDES() {

        try {
            KeyGenerator generador = KeyGenerator.getInstance("DES");
    
            generador.init(56, secureRandom);
    
            return generador.generateKey().getEncoded();
    
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al generar llave DES", e);
        }
    }

    public static int[][] generarLlaveHill() {
        int[][] llave = new int[3][3];

        do {
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    llave[i][j] = secureRandom.nextInt(256);
                }
            }
        } while (!HILL.esInvertible(llave));

        return llave;
    }
}
