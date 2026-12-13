package algoritmoscifradores;

// Los cifradores asimétricos administran internamente sus fragmentos.
// La salida no tiene por qué tener la misma longitud que la entrada.
public interface AlgoritmoCifradoAsimetrico {
    byte[] cifrar(byte[] datos);
    byte[] descifrar(byte[] datos);
}
