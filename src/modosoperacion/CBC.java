package modosoperacion;

import algoritmoscifradores.AlgoritmoCifradoBloques;

public class CBC extends ModoOperacion {
    // Implementacion manual de CBC

    public CBC(AlgoritmoCifradoBloques algoritmo) {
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

        VectorInicializacion.validarIV(vectorInicializacion, tamBloque);

        byte[] datosConPadding = Padding.generarPadding(datos, tamBloque);
        byte[] cifrado = new byte[datosConPadding.length];
        byte[] bloqueAnterior = vectorInicializacion;

        for (int i = 0; i < datosConPadding.length; i += tamBloque) {

            byte[] bloque = new byte[tamBloque];
            System.arraycopy(datosConPadding, i, bloque, 0, tamBloque);

            // XOR con el bloque anterior
            bloque = XOR.aplicarXOR(bloque, bloqueAnterior);

            byte[] bloqueCifrado = algoritmo.cifrarBloque(bloque);

            if (bloqueCifrado == null || bloqueCifrado.length != tamBloque) {
                throw new IllegalStateException("El algoritmo devolvió un bloque cifrado inválido");
            }

            System.arraycopy(bloqueCifrado, 0, cifrado, i, tamBloque);

            // Actualizar el bloque anterior
            bloqueAnterior = bloqueCifrado;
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

        VectorInicializacion.validarIV(vectorInicializacion, tamBloque);

        if (datos.length % tamBloque != 0) {
            throw new IllegalArgumentException("El tamaño de los datos no es múltiplo del tamaño del bloque");
        }

        byte[] descifrado = new byte[datos.length];
        byte[] bloqueAnterior = vectorInicializacion;

        for (int i = 0; i < datos.length; i += tamBloque) {

            byte[] bloqueCifrado = new byte[tamBloque];
            System.arraycopy(datos, i, bloqueCifrado, 0, tamBloque);

            byte[] bloqueDescifrado = algoritmo.descifrarBloque(bloqueCifrado);

            if (bloqueDescifrado == null || bloqueDescifrado.length != tamBloque) {
                throw new IllegalStateException("El algoritmo devolvió un bloque descifrado inválido");
            }

            // XOR con el bloque anterior
            bloqueDescifrado = XOR.aplicarXOR(bloqueDescifrado, bloqueAnterior);

            System.arraycopy(bloqueDescifrado, 0, descifrado, i, tamBloque);

            // Actualizar el bloque anterior
            bloqueAnterior = bloqueCifrado;
        }

        byte[] datosSinPadding = Padding.eliminarPadding(descifrado, tamBloque);
        return datosSinPadding;
    }
}
