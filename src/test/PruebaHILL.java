package test;

import algoritmoscifradores.HILL;

public class PruebaHILL {

    public static void main(String[] args) {

        int[][] llave = {
            {1, 2, 3},
            {0, 1, 4},
            {5, 6, 8}
        };
        HILL hill = new HILL(llave);

        byte[] original = {10, 20, 30};

        byte[] cifrado = hill.cifrarBloque(original);

        byte[] descifrado = hill.descifrarBloque(cifrado);

        System.out.println("Original: " + java.util.Arrays.toString(original));
        System.out.println("Cifrado: " + java.util.Arrays.toString(cifrado));
        System.out.println("Descifrado: " + java.util.Arrays.toString(descifrado));

        try {
            byte[] bloqueIncorrecto = {10, 20};
        
            hill.cifrarBloque(bloqueIncorrecto);
        
        } catch (IllegalArgumentException e) {
            System.out.println("Error controlado: " + e.getMessage());
        }

        try {
            int[][] llaveInvalida = {
                {2, 4, 6},
                {1, 3, 5},
                {2, 2, 4}
            };
        
            HILL hillInvalido = new HILL(llaveInvalida);
        
        } catch (IllegalArgumentException e) {
            System.out.println("Llave rechazada: " + e.getMessage());
        }
    }
    
}