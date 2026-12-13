package test;

import java.util.Arrays;
import procesamiento.Hash;

public class PruebaHash {

    public static void main(String[] args) {

        byte[] datos = "Hola mundo".getBytes();

        byte[] resultado = Hash.calcularSHA256(datos);

        

        System.out.println("Hash: " + Arrays.toString(resultado));
        System.out.println("Tamaño: " + resultado.length + " bytes");

        try {
            Hash.calcularSHA256(null);
        } catch (IllegalArgumentException e) {
            System.out.println("Error controlado: " + e.getMessage());
        }
        
    }
}
