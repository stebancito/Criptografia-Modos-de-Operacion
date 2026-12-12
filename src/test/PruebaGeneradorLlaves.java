
package test;

import algoritmoscifradores.AES;
import algoritmoscifradores.DES;
import algoritmoscifradores.GeneradorLlaves;
import javax.crypto.SecretKey;
import java.util.Arrays;

public class PruebaGeneradorLlaves {

    public static void main(String[] args) {

        // Generar llave AES
        SecretKey llaveAES = GeneradorLlaves.generarLlaveAES(128);

        // Convertir a bytes
        byte[] llaveAESBytes = llaveAES.getEncoded();

        // Crear objeto AES
        AES aes = new AES(llaveAESBytes);

        System.out.println("Tamaño llave AES: " + llaveAESBytes.length + " bytes");

        byte[] bloqueAES = new byte[16];
        byte[] cifradoAES = aes.cifrarBloque(bloqueAES);
        byte[] descifradoAES = aes.descifrarBloque(cifradoAES);

        System.out.println("AES recupera original: " +
            Arrays.equals(bloqueAES, descifradoAES));

        
        // Probar AES-192
        SecretKey llaveAES192 = GeneradorLlaves.generarLlaveAES(192);

        byte[] llaveAES192Bytes = llaveAES192.getEncoded();

        AES aes192 = new AES(llaveAES192Bytes);

        byte[] cifrado192 = aes192.cifrarBloque(bloqueAES);
        byte[] descifrado192 = aes192.descifrarBloque(cifrado192);

        System.out.println("\nTamaño llave AES-192: "
            + llaveAES192Bytes.length + " bytes");

        System.out.println("AES-192 recupera original: "
            + Arrays.equals(bloqueAES, descifrado192));


        // Probar AES-256
        SecretKey llaveAES256 = GeneradorLlaves.generarLlaveAES(256);

        byte[] llaveAES256Bytes = llaveAES256.getEncoded();

        AES aes256 = new AES(llaveAES256Bytes);

        byte[] cifrado256 = aes256.cifrarBloque(bloqueAES);
        byte[] descifrado256 = aes256.descifrarBloque(cifrado256);

        System.out.println("\nTamaño llave AES-256: "
            + llaveAES256Bytes.length + " bytes");

        System.out.println("AES-256 recupera original: "
            + Arrays.equals(bloqueAES, descifrado256));

        // Generar llave DES
        SecretKey llaveDES = GeneradorLlaves.generarLlaveDES();

        byte[] llaveDESBytes = llaveDES.getEncoded();

        DES des = new DES(llaveDESBytes);

        System.out.println("Tamaño llave DES: " + llaveDESBytes.length + " bytes");

        byte[] bloqueDES = new byte[8];
        byte[] cifradoDES = des.cifrarBloque(bloqueDES);
        byte[] descifradoDES = des.descifrarBloque(cifradoDES);

        System.out.println("DES recupera original: " +
            Arrays.equals(bloqueDES, descifradoDES));
    }
}
