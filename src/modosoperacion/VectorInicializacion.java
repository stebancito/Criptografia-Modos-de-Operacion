package modosoperacion;
import java.security.SecureRandom;

public class VectorInicializacion{

    private static final SecureRandom secureRandom = new SecureRandom();
    public static byte[] generarIV(int tamBloque){

        if(tamBloque < 1){
            throw new IllegalArgumentException("El tamaño de bloque debe ser mayor a 0");
        }

        byte[] vectorIni = new byte[tamBloque];

        secureRandom.nextBytes(vectorIni);

        return vectorIni;

    }
}