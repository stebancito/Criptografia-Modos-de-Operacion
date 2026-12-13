package procesamiento;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Hash {

    public static byte[] calcularSHA256(byte[] datos) {

        if (datos == null) {
            throw new IllegalArgumentException(
                "Los datos no pueden ser nulos"
            );
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(datos);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                "Error al calcular SHA-256", e
            );
        }
    }
}