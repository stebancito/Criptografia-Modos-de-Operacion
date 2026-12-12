package algoritmoscifradores;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class GeneradorLlaves {

    public static SecretKey generarLlaveAES(int bits) {

        if (bits != 128 && bits != 192 && bits != 256) {
            throw new IllegalArgumentException(
                "AES solamente admite llaves de 128, 192 o 256 bits"
            );
        }

        try {
            KeyGenerator generador = KeyGenerator.getInstance("AES");
    
            generador.init(bits);
    
            return generador.generateKey();
    
        } catch (Exception e) {
            throw new IllegalStateException("Error al generar llave AES", e);
        }
    }

    public static SecretKey generarLlaveDES() {

        try {
            KeyGenerator generador = KeyGenerator.getInstance("DES");
    
            generador.init(56);
    
            return generador.generateKey();
    
        } catch (Exception e) {
            throw new IllegalStateException("Error al generar llave DES", e);
        }
    }



}