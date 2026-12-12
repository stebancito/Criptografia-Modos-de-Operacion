package test;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Arrays;
import manejoimagenes.Imagenes;

public class PruebaImagenes {

    public static void main(String[] args) throws IOException {

        if (args.length != 1) {
            System.out.println("Indica la ruta de una imagen");
            return;
        }

        String ruta = args[0];

        // PRUEBA 1: Carga de una imagen real

        BufferedImage imagen = Imagenes.cargarImagen(ruta);

        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        byte[] rgb = Imagenes.extraerRGB(imagen);

        System.out.println("=== INFORMACION DE IMAGEN ===");
        System.out.println("Archivo: " + ruta);
        System.out.println("Ancho: " + ancho);
        System.out.println("Alto: " + alto);
        System.out.println("Pixeles: " + ((long) ancho * alto));
        System.out.println("Bytes RGB: " + rgb.length);

        verificar(
            rgb.length == (long) ancho * alto * 3,
            "Longitud correcta del arreglo RGB"
        );

        // PRUEBA 2: Imagen con colores conocidos

        BufferedImage conocida = new BufferedImage(
            2, 2, BufferedImage.TYPE_INT_RGB
        );

        conocida.setRGB(0, 0, 0xFF0000);
        conocida.setRGB(1, 0, 0x00FF00);
        conocida.setRGB(0, 1, 0x0000FF);
        conocida.setRGB(1, 1, 0xFFFFFF);

        byte[] esperado = {
            -1, 0, 0,
            0, -1, 0,
            0, 0, -1,
            -1, -1, -1
        };

        byte[] obtenido = Imagenes.extraerRGB(conocida);

        verificar(
            Arrays.equals(esperado, obtenido),
            "Extraccion RGB de colores conocidos"
        );

        // PRUEBA 3: Reconstruccion de imagen

        BufferedImage reconstruida =
            Imagenes.reconstruirImagen(rgb, ancho, alto);

        byte[] rgbRecuperado =
            Imagenes.extraerRGB(reconstruida);

        verificar(
            Arrays.equals(rgb, rgbRecuperado),
            "Recuperacion de componentes RGB"
        );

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