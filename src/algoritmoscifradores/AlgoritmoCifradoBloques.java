package algoritmoscifradores;
/**
 * Define las operaciones básicas de un algoritmo
 * de cifrado por bloques.
 * Los bloques de entrada y salida tienen el tamaño indicado por
 * obtenerTamanoBloque. No se modifican los arreglos recibidos.
 * La llave se configura al crear el algoritmo; no se aplica padding ni IV.
 * Cada bloque se procesa de forma independiente.
 * Las instancias se utilizan de forma secuencial.
 */
public interface AlgoritmoCifradoBloques {

    int obtenerTamanoBloque();

    byte[] cifrarBloque(byte[] bloque);

    byte[] descifrarBloque(byte[] bloque);
}
