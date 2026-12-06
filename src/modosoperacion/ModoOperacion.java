package modosoperacion;
import algoritmoscifradores.AlgoritmoCifrado;

/**
 * Define las operaciones de cifrado y descifrado
 * de un conjunto de datos mediante un algoritmo
 * de cifrado por bloques.
 */
public interface ModoOperacion {

    byte[] cifrar(
        byte[] datos,
        AlgoritmoCifrado algoritmo,
        byte[] vector_inicializacion
    );

    byte[] descifrar(
        byte[] datos,
        AlgoritmoCifrado algoritmo,
        byte[] vector_inicializacion
    );
}
