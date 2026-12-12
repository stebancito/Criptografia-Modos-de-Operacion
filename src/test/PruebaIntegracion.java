package test;

import algoritmoscifradores.AES;
import algoritmoscifradores.GeneradorLlaves;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import manejoarchivos.Archivos;
import manejoimagenes.Imagenes;
import modosoperacion.CBC;
import modosoperacion.VectorInicializacion;

public class PruebaIntegracion {

    private static final HexFormat HEX = HexFormat.ofDelimiter(" ").withUpperCase();
    private static final int BYTES_MUESTRA = 32;

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Uso: java -cp out test.PruebaIntegracion <ruta-imagen>");
            return;
        }

        String ruta = args[0];
        int bitsLlave = 128;
        Path carpetaBase = Path.of("resultados_prueba");
        Files.createDirectories(carpetaBase);
        Path carpeta = Files.createTempDirectory(carpetaBase, "AES_CBC_");
        Path rutaCifrada = carpeta.resolve("cifrada.bin");
        Path rutaRecuperada = carpeta.resolve("recuperada_" + Path.of(ruta).getFileName());

        System.out.println("=== PRUEBA DE INTEGRACION: AES + CBC ===");
        System.out.println("Se cifra el archivo completo, no el arreglo RGB.");
        System.out.println("AVISO: la llave se imprime solo para esta prueba academica.");

        // 1. Cargar la imagen y leer todos los bytes del archivo.
        System.out.println("\n[1] CARGA DE IMAGEN Y LECTURA BINARIA");
        BufferedImage imagen = Imagenes.cargarImagen(ruta);
        verificar(imagen != null, "Imagen valida");
        byte[] original = Archivos.leerArchivo(ruta);
        long tamanoArchivo = Archivos.obtenerTamano(ruta);
        byte[] rgb = Imagenes.extraerRGB(imagen);

        System.out.println("Archivo original: " + ruta);
        System.out.println("Dimensiones: " + imagen.getWidth() + " x " + imagen.getHeight());
        System.out.println("Tamano del archivo: " + tamanoArchivo + " bytes");
        System.out.println("Componentes RGB: " + rgb.length + " bytes (solo inspeccion)");
        mostrarMuestra("RGB", rgb);
        mostrarMuestra("Archivo original", original);
        verificar(original.length == tamanoArchivo, "Lectura binaria completa");
        verificar(rgb.length == (long) imagen.getWidth() * imagen.getHeight() * 3,
                "Longitud RGB correcta");

        // 2. Generar una llave AES y un IV nuevo para este cifrado.
        System.out.println("\n[2] CONFIGURACION CRIPTOGRAFICA");
        byte[] llave = GeneradorLlaves.generarLlaveAES(bitsLlave);
        AES aes = new AES(llave);
        int tamBloque = aes.obtenerTamanoBloque();
        byte[] iv = VectorInicializacion.generarIV(tamBloque);
        CBC cbc = new CBC(aes);

        System.out.println("Algoritmo: AES-" + bitsLlave);
        System.out.println("Modo: CBC");
        System.out.println("Padding: PKCS#7");
        System.out.println("Tamano de bloque: " + tamBloque + " bytes");
        System.out.println("Llave (" + llave.length + " bytes): " + HEX.formatHex(llave));
        System.out.println("IV (" + iv.length + " bytes): " + HEX.formatHex(iv));
        verificar(llave.length == bitsLlave / 8, "Longitud de llave correcta");
        verificar(tamBloque == 16 && iv.length == tamBloque, "Bloque e IV correctos");

        // 3. Cifrar el archivo completo con nuestra implementacion CBC.
        System.out.println("\n[3] CIFRADO DEL ARCHIVO");
        int paddingEsperado = tamBloque - original.length % tamBloque;
        long inicio = System.nanoTime();
        byte[] cifrado = cbc.manejarCifrado(original, iv);
        long tiempoCifrado = System.nanoTime() - inicio;

        System.out.println("Bytes originales: " + original.length);
        System.out.println("Bytes de padding esperados: " + paddingEsperado);
        System.out.println("Bytes cifrados: " + cifrado.length);
        System.out.println("Bloques cifrados: " + cifrado.length / tamBloque);
        System.out.printf(Locale.ROOT, "Tiempo de cifrado: %.3f ms%n", tiempoCifrado / 1_000_000.0);
        mostrarMuestra("Datos cifrados", cifrado);
        verificar(cifrado.length == (long) original.length + paddingEsperado,
                "Longitud cifrada conforme a PKCS#7");

        // 4. Exportar los datos cifrados y volver a leerlos.
        System.out.println("\n[4] EXPORTACION Y LECTURA DEL CIFRADO");
        Archivos.guardarArchivo(rutaCifrada.toString(), cifrado);
        byte[] cifradoLeido = Archivos.leerArchivo(rutaCifrada.toString());
        System.out.println("Archivo cifrado: " + rutaCifrada);
        System.out.println("Tamano en disco: " + Archivos.obtenerTamano(rutaCifrada.toString()) + " bytes");
        verificar(Arrays.equals(cifrado, cifradoLeido), "Cifrado exportado sin alteraciones");

        // 5. Crear una instancia nueva con la misma llave y usar el mismo IV.
        System.out.println("\n[5] DESCIFRADO DEL ARCHIVO");
        AES aesDescifrado = new AES(llave);
        CBC cbcDescifrado = new CBC(aesDescifrado);
        System.out.println("Se reutilizan la llave original y el IV original.");
        inicio = System.nanoTime();
        byte[] recuperado = cbcDescifrado.manejarDescifrado(cifradoLeido, iv);
        long tiempoDescifrado = System.nanoTime() - inicio;
        System.out.println("Bytes recuperados: " + recuperado.length);
        System.out.printf(Locale.ROOT, "Tiempo de descifrado: %.3f ms%n", tiempoDescifrado / 1_000_000.0);
        mostrarMuestra("Datos recuperados", recuperado);
        verificar(Arrays.equals(original, recuperado), "Bytes originales recuperados exactamente");

        // 6. Guardar los bytes sin recodificar la imagen con ImageIO.write.
        System.out.println("\n[6] GUARDADO Y VALIDACION DE LA IMAGEN RECUPERADA");
        Archivos.guardarArchivo(rutaRecuperada.toString(), recuperado);
        byte[] recuperadoDisco = Archivos.leerArchivo(rutaRecuperada.toString());
        BufferedImage imagenRecuperada = Imagenes.cargarImagen(rutaRecuperada.toString());
        verificar(imagenRecuperada != null, "La imagen recuperada se puede abrir");
        verificar(Arrays.equals(original, recuperadoDisco), "Archivos identicos byte por byte");
        verificar(imagen.getWidth() == imagenRecuperada.getWidth()
                && imagen.getHeight() == imagenRecuperada.getHeight(), "Dimensiones conservadas");
        verificar(Arrays.equals(rgb, Imagenes.extraerRGB(imagenRecuperada)), "Componentes RGB conservados");
        System.out.println("Imagen recuperada: " + rutaRecuperada);
        System.out.println("Tamano recuperado: " + Archivos.obtenerTamano(rutaRecuperada.toString()) + " bytes");

        System.out.println("\n=== RESULTADO FINAL ===");
        System.out.println("Original:   " + original.length + " bytes");
        System.out.println("Cifrado:    " + cifrado.length + " bytes");
        System.out.println("Recuperado: " + recuperadoDisco.length + " bytes");
        System.out.println("[OK] Todas las pruebas de AES + CBC superadas.");
        System.out.println("Resultados: " + carpeta.toAbsolutePath());
        System.out.println("La llave y el IV permanecen en memoria; el .bin no incluye metadatos.");
    }

    private static void mostrarMuestra(String etiqueta, byte[] datos) {
        int cantidad = Math.min(BYTES_MUESTRA, datos.length);
        System.out.println(etiqueta + " (primeros " + cantidad + " bytes, HEX): "
                + HEX.formatHex(datos, 0, cantidad) + (cantidad < datos.length ? " ..." : ""));
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("[ERROR] " + mensaje);
        }
        System.out.println("[OK] " + mensaje);
    }
}