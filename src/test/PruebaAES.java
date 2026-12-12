
package test;

import algoritmoscifradores.AES;
import java.util.Arrays;

public class PruebaAES {

    public static void main(String[] args) {

        byte[] llave = new byte[16];

        AES aes = new AES(llave);

        byte[] original = {
            10, 20, 30, 40,
            50, 60, 70, 80,
            90, 100, 110, 120,
            1, 2, 3, 4
        };

        byte[] cifrado = aes.cifrarBloque(original);
        byte[] descifrado = aes.descifrarBloque(cifrado);

        System.out.println("Original: " + Arrays.toString(original));
        System.out.println("Cifrado: " + Arrays.toString(cifrado));
        System.out.println("Descifrado: " + Arrays.toString(descifrado));

        System.out.println(
            "¿Coinciden? " + Arrays.equals(original, descifrado)
        );

        try {
            byte[] llaveInvalida = new byte[20];
        
            AES aesInvalido = new AES(llaveInvalida);
        
        } catch (IllegalArgumentException e) {
            System.out.println("Llave rechazada: " + e.getMessage());
        }

        try {
            byte[] bloqueIncorrecto = new byte[10];
        
            aes.cifrarBloque(bloqueIncorrecto);
        
        } catch (IllegalArgumentException e) {
            System.out.println("Bloque rechazado: " + e.getMessage());
        }
    }
}
