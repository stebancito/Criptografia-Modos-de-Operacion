package manejoimagenes;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Imagenes {

    public static BufferedImage cargarImagen(String ruta) throws IOException {
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta de la imagen no puede ser nula o vacía");
        }
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            throw new FileNotFoundException("El archivo de imagen no existe: " + ruta);
        }
        return ImageIO.read(archivo);
    }

    public static void guardarImagen(BufferedImage imagen, String ruta) throws IOException {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula");
        }
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta de la imagen no puede ser nula o vacía");
        }
        File archivo = new File(ruta);
        ImageIO.write(imagen, "jpg", archivo);
    }

    public static byte[] toArregloBytes(BufferedImage imagen) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        // Creamos un arreglo de bytes para almacenar los valores RGB de cada pixel
        // El arreglo queda como [ R1, G1, B1, R2, G2, B2, ... , RN, GN, BN ]
        byte[] bytesRGB = new byte[ancho * alto * 3];
        int idx = 0;

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = imagen.getRGB(x, y);

                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;

                bytesRGB[idx++] = (byte) r;
                bytesRGB[idx++] = (byte) g;
                bytesRGB[idx++] = (byte) b;
            }
        }

        return bytesRGB;
    }

    public static BufferedImage reconstruirImagen(byte[] datos, int ancho, int alto) {
        if (datos == null || datos.length != ancho * alto * 3) {
            throw new IllegalArgumentException("El arreglo de bytes no es válido para la imagen especificada");
        }

        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        int idx = 0;

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int r = datos[idx++] & 0xFF;
                int g = datos[idx++] & 0xFF;
                int b = datos[idx++] & 0xFF;

                int pixel = (r << 16) | (g << 8) | b;
                imagen.setRGB(x, y, pixel);
            }
        }

        return imagen;
    }


}
