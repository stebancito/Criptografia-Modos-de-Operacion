
package modosoperacion;
import java.util.Arrays;

/**
 * Clase para manejar el padding en operaciones de cifrado.
 * Padding
 */

public class Padding {

    public static byte[] generarPadding(byte[] datos, int tamBloque) {

        if (datos == null) {
            throw new IllegalArgumentException(
                "El arreglo de datos no puede ser nulo");
        }

        if (tamBloque < 1 || tamBloque > 255) {
            throw new IllegalArgumentException(
                "El tamaño de bloque debe estar entre 1 y 255");
        }

        int tamDatos = datos.length;
        int padding = tamBloque - (tamDatos % tamBloque);
        int tamResultado = tamDatos + padding;

        byte[] resultado = Arrays.copyOf(datos, tamResultado);

        Arrays.fill(resultado, tamDatos, tamResultado, (byte) padding);

        return resultado;
    }

    public static byte[] eliminarPadding(byte[] datos, int tamBloque) {

        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException(
                "El arreglo no puede ser nulo ni estar vacío");
        }

        if (tamBloque < 1 || tamBloque > 255) {
            throw new IllegalArgumentException(
                "El tamaño de bloque debe estar entre 1 y 255");
        }

        int tamDatos = datos.length;

        if (tamDatos % tamBloque != 0) {
            throw new IllegalArgumentException(
                "La longitud debe ser múltiplo del tamaño de bloque");
        }

        int padding = Byte.toUnsignedInt(datos[tamDatos - 1]);

        if (padding < 1 || padding > tamBloque) {
            throw new IllegalArgumentException("Padding inválido");
        }

        for (int i = tamDatos - padding; i < tamDatos; i++) {
            if (Byte.toUnsignedInt(datos[i]) != padding) {
                throw new IllegalArgumentException("Padding inválido");
            }
        }

        return Arrays.copyOf(datos, tamDatos - padding);
    }
}
