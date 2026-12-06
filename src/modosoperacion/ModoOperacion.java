package modosoperacion;
import algoritmoscifradores.AlgoritmoCifrado;

/**
 * Define las operaciones de cifrado y descifrado
 * de un conjunto de datos mediante un algoritmo
 * de cifrado por bloques.
 */

public abstract class ModoOperacion {

    protected final AlgoritmoCifrado algoritmo;

    protected ModoOperacion(AlgoritmoCifrado algoritmo) {

        if (algoritmo == null) {
            throw new IllegalArgumentException(
                "El algoritmo de cifrado no puede ser nulo"
            );
        }

        this.algoritmo = algoritmo;
    }

    public abstract byte[]  manejarCifrado(
        byte[] datos,
        byte[] vectorInicializacion
    );

    public abstract byte[] manejarDescifrado(
        byte[] datos,
        byte[] vectorInicializacion
    );
}