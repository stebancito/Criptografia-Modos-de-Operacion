package test;

import algoritmoscifradores.*;
import modosoperacion.*;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;

public class PruebaNucleo {

    private static final SecureRandom random = new SecureRandom();
    private static int pruebas = 0;

    public static void main(String[] args) {
        for (int bits : new int[] {128, 192, 256}) {
            byte[] llave = GeneradorLlaves.generarLlaveAES(bits);
            comprobar(llave.length == bits / 8, "Longitud de llave AES");
            probarModos(new AES(llave), new AES(llave));
        }

        byte[] llaveDES = GeneradorLlaves.generarLlaveDES();
        comprobar(llaveDES.length == 8, "Longitud de llave DES");
        probarModos(new DES(llaveDES), new DES(llaveDES));

        for (int i = 0; i < 100; i++) {
            int[][] llaveHill = GeneradorLlaves.generarLlaveHill();
            probarModos(new HILL(llaveHill), new HILL(llaveHill));
        }

        HexFormat hex = HexFormat.of();
        AES aes = new AES(hex.parseHex("000102030405060708090a0b0c0d0e0f"));
        comprobar(Arrays.equals(aes.cifrarBloque(hex.parseHex("00112233445566778899aabbccddeeff")),
            hex.parseHex("69c4e0d86a7b0430d8cdb78070b4c55a")), "Vector AES");
        DES des = new DES(hex.parseHex("133457799bbcdff1"));
        comprobar(Arrays.equals(des.cifrarBloque(hex.parseHex("0123456789abcdef")),
            hex.parseHex("85e813540f0ab405")), "Vector DES");

        rechazar(() -> new AES(null));
        rechazar(() -> new AES(new byte[15]));
        rechazar(() -> new DES(null));
        rechazar(() -> new DES(new byte[7]));
        rechazar(() -> new HILL(new int[3][3]));
        rechazar(() -> GeneradorLlaves.generarLlaveAES(64));
        rechazar(() -> aes.cifrarBloque(new byte[15]));
        rechazar(() -> des.descifrarBloque(null));
        rechazar(() -> new HILL(GeneradorLlaves.generarLlaveHill()).cifrarBloque(new byte[2]));

        System.out.println("Todas las pruebas pasaron: " + pruebas);
    }

    private static void probarModos(AlgoritmoCifradoBloques cifrador,
                                     AlgoritmoCifradoBloques descifrador) {
        ModoOperacion[] cifrado = {new ECB(cifrador), new CBC(cifrador), new CFB(cifrador)};
        ModoOperacion[] descifrado = {new ECB(descifrador), new CBC(descifrador), new CFB(descifrador)};
        int tam = cifrador.obtenerTamanoBloque();
        int[] longitudes = {0, 1, tam - 1, tam, tam + 1, 2 * tam, 2 * tam + 1, 1000};

        for (int modo = 0; modo < cifrado.length; modo++) {
            for (int longitud : longitudes) {
                byte[] datos = new byte[longitud];
                random.nextBytes(datos);
                byte[] original = datos.clone();
                byte[] iv = modo == 0 ? null : VectorInicializacion.generarIV(tam);
                byte[] resultado = cifrado[modo].manejarCifrado(datos, iv);
                byte[] recuperado = descifrado[modo].manejarDescifrado(resultado, iv);
                comprobar(Arrays.equals(original, recuperado), "Recuperacion de datos");
                comprobar(Arrays.equals(original, datos), "Datos de entrada sin cambios");
                int longitudEsperada = modo == 2 ? longitud : (longitud / tam + 1) * tam;
                comprobar(resultado.length == longitudEsperada, "Longitud del cifrado");
            }
        }
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
        pruebas++;
    }

    private static void rechazar(Runnable operacion) {
        try {
            operacion.run();
        } catch (IllegalArgumentException e) {
            pruebas++;
            return;
        }
        throw new AssertionError("Se esperaba IllegalArgumentException");
    }
}
