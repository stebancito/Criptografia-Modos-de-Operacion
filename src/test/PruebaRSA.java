package test;

import algoritmoscifradores.RSA;
import manejoarchivos.ArchivoCifrado;
import manejoarchivos.Archivos;
import manejoarchivos.GestorArchivoCifrado;
import manejoimagenes.Imagenes;
import procesamiento.Hash;
import procesamiento.MotorCriptografico;
import java.awt.image.BufferedImage;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import javax.imageio.ImageIO;

public class PruebaRSA {
    public static void main(String[] args) throws Exception {
        // Ejemplo matemático clásico: p=61, q=53, e=17, d=2753, n=3233.
        BigInteger n = BigInteger.valueOf(3233);
        BigInteger[] publica = {BigInteger.valueOf(17), n};
        BigInteger[] privada = {BigInteger.valueOf(2753), n};
        BigInteger c = RSA.cifrar(BigInteger.valueOf(65), publica);
        comprobar(c.equals(BigInteger.valueOf(2790)), "Vector de cifrado matemático");
        comprobar(RSA.descifrar(c, privada).equals(BigInteger.valueOf(65)), "Vector de descifrado matemático");
        comprobar(Arrays.equals(new byte[]{0, -1, 0}, new RSA(publica, privada).descifrar(
                new RSA(publica, privada).cifrar(new byte[]{0, -1, 0}))), "Módulo pequeño y ceros");
        System.out.println("RSA matemático: OK");

        RSA.ParLlaves par = RSA.generarParLlaves(1024);
        RSA cifrador = new RSA(par.publica, null);
        RSA descifrador = new RSA(null, par.privada);
        RSA ambos = new RSA(par.publica, par.privada);
        comprobar(par.publica[0].multiply(par.privada[0]).mod(par.phi).equals(BigInteger.ONE), "e*d mod phi");
        comprobar(!par.p.equals(par.q), "Primos distintos");
        int fragmento = (par.publica[1].bitLength() - 2) / 8;
        int bloqueCifrado = (par.publica[1].bitLength() + 7) / 8;
        Random aleatorio = new Random(123);
        for (int longitud : new int[]{1, 2, fragmento - 1, fragmento, fragmento + 1, 2 * fragmento, 2 * fragmento + 1}) {
            byte[] datos = new byte[longitud];
            aleatorio.nextBytes(datos);
            datos[0] = 0;
            datos[longitud - 1] = 0;
            byte[] cifrado = cifrador.cifrar(datos);
            comprobar(cifrado.length == ((longitud + fragmento - 1) / fragmento) * bloqueCifrado, "Longitud cifrada");
            comprobar(Arrays.equals(datos, descifrador.descifrar(cifrado)), "Recuperación de " + longitud + " bytes");
        }
        byte[] ceros = new byte[fragmento * 2 + 5];
        comprobar(Arrays.equals(ceros, descifrador.descifrar(cifrador.cifrar(ceros))), "Arreglo de ceros");
        System.out.println("RSA bytes: OK (ceros, bloques completos y parciales)");

        byte[] datos = {0, 1, -1, 0};
        byte[] cifrado = cifrador.cifrar(datos);
        esperarError(() -> cifrador.descifrar(cifrado));
        esperarError(() -> descifrador.cifrar(datos));
        esperarError(() -> new RSA(null, null));
        esperarError(() -> new RSA(new BigInteger[]{BigInteger.ONE, n}, null));
        esperarError(() -> new RSA(new BigInteger[]{null, n}, null));
        esperarError(() -> cifrador.cifrar(null));
        esperarError(() -> cifrador.cifrar(new byte[0]));
        esperarError(() -> descifrador.descifrar(Arrays.copyOf(cifrado, cifrado.length - 1)));
        esperarError(() -> descifrador.descifrar(new byte[bloqueCifrado]));
        esperarError(() -> RSA.cifrar(n, publica));
        System.out.println("RSA validaciones: OK");

        Path carpeta = Files.createTempDirectory("prueba-rsa-");
        BufferedImage imagen = new BufferedImage(21, 17, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < imagen.getHeight(); y++) {
            for (int x = 0; x < imagen.getWidth(); x++) {
                imagen.setRGB(x, y, (x * 9 << 16) | (y * 13 << 8) | (x % 3 == 0 ? 0 : 255));
            }
        }
        RSA.ParLlaves otroPar = RSA.generarParLlaves(1024);
        RSA llaveIncorrecta = new RSA(null, otroPar.privada);
        esperarError(() -> new RSA(par.publica, otroPar.privada));
        for (String formato : new String[]{"bmp", "png", "jpg", "jpeg"}) {
            Path original = carpeta.resolve("original." + formato);
            Path destino = carpeta.resolve("original." + formato + ".enc");
            Path recuperada = carpeta.resolve("recuperada." + formato);
            comprobar(ImageIO.write(imagen, formato, original.toFile()), "Guardar imagen de prueba");
            ArchivoCifrado archivo = MotorCriptografico.cifrarArchivo(original.toString(), cifrador);
            comprobar("RSA".equals(archivo.getAlgoritmo()) && "NINGUNO".equals(archivo.getModoOperacion())
                    && archivo.getVectorInicializacion().length == 0, "Metadatos RSA");
            GestorArchivoCifrado.guardar(destino.toString(), archivo);
            ArchivoCifrado cargado = GestorArchivoCifrado.cargar(destino.toString());
            byte[] recuperados = MotorCriptografico.descifrarArchivo(cargado, descifrador);
            Archivos.guardarArchivo(recuperada.toString(), recuperados);
            comprobar(Arrays.equals(Files.readAllBytes(original), Files.readAllBytes(recuperada)), "Archivo exacto");
            comprobar(Arrays.equals(cargado.getHashOriginal(), Hash.calcularSHA256(recuperados)), "SHA-256 archivo");
            esperarError(() -> MotorCriptografico.descifrarArchivo(cargado, llaveIncorrecta));
            byte[] hashAlterado = cargado.getHashOriginal();
            hashAlterado[0] ^= 1;
            ArchivoCifrado alterado = new ArchivoCifrado("RSA", "NINGUNO", cargado.getNombreOriginal(),
                    hashAlterado, null, cargado.getDatosCifrados());
            esperarError(() -> MotorCriptografico.descifrarArchivo(alterado, descifrador));
            BufferedImage cargada = Imagenes.cargarImagen(original.toString());
            var rgb = MotorCriptografico.demostrarRGB(cargada, ambos);
            comprobar(rgb.hashesCoinciden(), "SHA-256 RGB");
            comprobar(Arrays.equals(Imagenes.extraerRGB(cargada), Imagenes.extraerRGB(rgb.imagenRecuperada())), "RGB exacto");
            Imagenes.guardarImagen(rgb.imagenCifrada(), carpeta.resolve("rgb-cifrado-" + formato + ".png").toString());
            System.out.println("RSA + " + formato.toUpperCase() + ": OK archivo, SHA-256, RGB y llave incorrecta");
        }
        System.out.println("Archivos de prueba: " + carpeta);
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static void esperarError(Runnable operacion) {
        try {
            operacion.run();
        } catch (IllegalArgumentException | IllegalStateException esperado) {
            return;
        }
        throw new AssertionError("Se esperaba una excepción");
    }
}
