
package test;

import algoritmoscifradores.DES;
import java.util.Arrays;

public class PruebaDES {

    public static void main(String[] args) {

        byte[] llave = {
            1, 2, 3, 4, 5, 6, 7, 8
        };

        DES des = new DES(llave);

        byte[] original = {
            10, 20, 30, 40, 50, 60, 70, 80
        };

        byte[] cifrado = des.cifrarBloque(original);
        byte[] descifrado = des.descifrarBloque(cifrado);

        System.out.println("Original: " + Arrays.toString(original));
        System.out.println("Cifrado: " + Arrays.toString(cifrado));
        System.out.println("Descifrado: " + Arrays.toString(descifrado));

        System.out.println(
            "¿Coinciden? " + Arrays.equals(original, descifrado)
        );

        try {
            byte[] llaveInvalida = new byte[16];
        
            DES desInvalido = new DES(llaveInvalida);
        
        } catch (IllegalArgumentException e) {
            System.out.println("Llave rechazada: " + e.getMessage());
        }

        try {
            byte[] bloqueIncorrecto = new byte[10];
        
            des.cifrarBloque(bloqueIncorrecto);
        
        } catch (IllegalArgumentException e) {
            System.out.println("Bloque rechazado: " + e.getMessage());
        }
    }
}
