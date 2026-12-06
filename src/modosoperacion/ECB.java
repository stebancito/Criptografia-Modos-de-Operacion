package modosoperacion;

import algoritmoscifradores.AlgoritmoCifrado;
import java.util.Arrays;

public class ECB extends ModoOperacion {

    public ECB(AlgoritmoCifrado algoritmo) {
        super(algoritmo);
    }

    @Override
    public byte[] manejarCifrado(byte[] datos, byte[] vectorInicializacion) {

        if (datos == null) {
            throw new IllegalArgumentException("El arreglo de datos no puede ser nulo");
        }

        int tamBloque = algoritmo.obtenerTamanoBloque();

        if (tamBloque < 1 || tamBloque > 255) {
            throw new IllegalStateException("El algoritmo proporciona un tamaño de bloque inválido");
        }

        byte[] datosConPadding = Padding.generarPadding(datos, tamBloque);

        byte[] cifrado = new byte[datosConPadding.length];

        for (int i = 0; i < datosConPadding.length; i += tamBloque) {

            byte[] bloque = Arrays.copyOfRange(
                datosConPadding, i, i + tamBloque
            );

            byte[] bloqueCifrado = algoritmo.cifrarBloque(bloque);

            if (bloqueCifrado == null || bloqueCifrado.length != tamBloque) {
                throw new IllegalStateException("El algoritmo devolvió un bloque cifrado inválido");
            }

            System.arraycopy(bloqueCifrado, 0, cifrado, i, tamBloque);
        }

        return cifrado;
    }

    @Override
    public byte[] manejarDescifrado(byte[] datos, byte[] vectorInicializacion) {

        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("El arreglo de datos no puede ser nulo ni vacío");
        }

        int tamBloque = algoritmo.obtenerTamanoBloque();

        if (tamBloque < 1 || tamBloque > 255) {
            throw new IllegalStateException("El algoritmo proporciona un tamaño de bloque inválido");
        }

        if (datos.length % tamBloque != 0) {
            throw new IllegalArgumentException("La longitud de los datos debe ser múltiplo del tamaño de bloque");
        }

        byte[] decifrado = new byte[datos.length];

        for (int i = 0; i < datos.length; i += tamBloque) {

            byte[] bloque = Arrays.copyOfRange(datos, i, i + tamBloque);

            byte[] bloqueDecifrado = algoritmo.descifrarBloque(bloque);

            if (bloqueDecifrado == null || bloqueDecifrado.length != tamBloque) {
                throw new IllegalStateException("El algoritmo devolvió un bloque descifrado inválido");
            }

            System.arraycopy(bloqueDecifrado, 0, decifrado, i, tamBloque);
        }

        byte[] datosSinPadding = Padding.eliminarPadding(
            decifrado, tamBloque
        );

        return datosSinPadding;
    }
}