package algoritmoscifradores;
/**
 * Define las operaciones básicas de un algoritmo
 * de cifrado por bloques.
 */
public interface AlgoritmoCifradoBloques {

    int obtenerTamanoBloque();

    byte[] cifrarBloque(byte[] bloque);

    byte[] descifrarBloque(byte[] bloque);
}
