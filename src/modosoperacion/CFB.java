package modosoperacion;

public class CFB extends ModoOperacion {
    // Implementacion manual de CFB

    public CFB(algoritmoscifradores.AlgoritmoCifradoBloques algoritmo) {
        super(algoritmo);
    }

    @Override
    public byte[] manejarCifrado(byte[] datos, byte[] vectorInicializacion) {
        if (datos == null) {
            throw new IllegalArgumentException("El arreglo de datos no puede ser nulo");
        }

        int tamBloque = algoritmo.obtenerTamanoBloque();

        if (tamBloque < 1) {
            throw new IllegalStateException("El algoritmo proporciona un tamaño de bloque inválido");
        }

        VectorInicializacion.validarIV(vectorInicializacion, tamBloque);

        byte[] cifrado = new byte[datos.length];
        byte[] bloqueAnterior = vectorInicializacion;

        int longitudBloqueActual;

        for (int i = 0; i < datos.length; i += tamBloque) {

            byte[] bloque = new byte[tamBloque];
            longitudBloqueActual = Math.min(tamBloque, datos.length - i);
            System.arraycopy(datos, i, bloque, 0, longitudBloqueActual);

            // Cifrar el bloque anterior
            byte[] bloqueCifrado = algoritmo.cifrarBloque(bloqueAnterior);

            if (bloqueCifrado == null || bloqueCifrado.length != tamBloque) {
                throw new IllegalStateException("El algoritmo devolvió un bloque cifrado inválido");
            }

            // XOR con el bloque de datos
            byte[] bloqueXOR = XOR.aplicarXOR(bloque, bloqueCifrado);

            System.arraycopy(bloqueXOR, 0, cifrado, i, longitudBloqueActual);

            // Actualizar el bloque anterior
            bloqueAnterior = bloqueXOR;
        }

        return cifrado;
    }

    @Override
    public byte[] manejarDescifrado(byte[] datosCifrados, byte[] vectorInicializacion) {
        if (datosCifrados == null) {
            throw new IllegalArgumentException("El arreglo de datos no puede ser nulo");
        }

        int tamBloque = algoritmo.obtenerTamanoBloque();

        if (tamBloque < 1) {
            throw new IllegalStateException("El algoritmo proporciona un tamaño de bloque inválido");
        }

        VectorInicializacion.validarIV(vectorInicializacion, tamBloque);

        byte[] descifrado = new byte[datosCifrados.length];
        byte[] bloqueAnterior = vectorInicializacion;

        int longitudBloqueActual;

        for (int i = 0; i < datosCifrados.length; i += tamBloque) {

            byte[] bloqueDatosCifrados = new byte[tamBloque];

            longitudBloqueActual = Math.min(tamBloque, datosCifrados.length - i);
            System.arraycopy(datosCifrados, i, bloqueDatosCifrados, 0, longitudBloqueActual);

            // Cifrar el bloque anterior
            byte[] bloqueCifrado = algoritmo.cifrarBloque(bloqueAnterior);

            if (bloqueCifrado == null || bloqueCifrado.length != tamBloque) {
                throw new IllegalStateException("El algoritmo devolvió un bloque cifrado inválido");
            }

            // XOR con el bloque de datos
            byte[] bloqueXOR = XOR.aplicarXOR(bloqueDatosCifrados, bloqueCifrado);

            System.arraycopy(bloqueXOR, 0, descifrado, i, longitudBloqueActual);

            // Actualizar el bloque anterior
            bloqueAnterior = bloqueDatosCifrados;
        }

        return descifrado;
    }
}