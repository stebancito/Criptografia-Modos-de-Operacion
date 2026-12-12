package test;

import manejoarchivos.Archivos;
import manejoimagenes.Imagenes;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.io.IOException;

public class PruebaArchivos {

    public static void main(String[] args) throws IOException {

        if (args.length != 1) {
            System.out.println("Indica la ruta de una imagen");
            return;
        }

        String rutaOriginal = args[0];

        Path directorio = Files.createTempDirectory(
            Path.of("resultados_prueba"),
            "copia_"
        );

        String nombre = Path.of(rutaOriginal)
                            .getFileName()
                            .toString();

        String rutaCopia = directorio.resolve(nombre).toString();

        // PRUEBA 1: Lectura binaria

        byte[] original = Archivos.leerArchivo(rutaOriginal);

        long tamanoOriginal =
            Archivos.obtenerTamano(rutaOriginal);

        verificar(
            original.length == tamanoOriginal,
            "Lectura completa del archivo"
        );

        // PRUEBA 2: Escritura binaria

        Archivos.guardarArchivo(rutaCopia, original);

        byte[] copia = Archivos.leerArchivo(rutaCopia);

        verificar(
            original.length == copia.length,
            "Longitud original conservada"
        );

        // PRUEBA 3: Igualdad binaria

        verificar(
            Arrays.equals(original, copia),
            "Todos los bytes son identicos"
        );

        // PRUEBA 4: La copia sigue siendo una imagen valida

        verificar(
            Imagenes.cargarImagen(rutaCopia) != null,
            "La imagen recuperada se puede abrir"
        );

        System.out.println("\n=== RESULTADOS ===");
        System.out.println("Original: " + rutaOriginal);
        System.out.println("Copia: " + rutaCopia);
        System.out.println("Tamano original: " + tamanoOriginal);
        System.out.println("Tamano copia: " + copia.length);

        System.out.println("\nTodas las pruebas superadas.");
    }

    private static void verificar(
        boolean condicion, String mensaje
    ) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }

        System.out.println("[OK] " + mensaje);
    }
}
