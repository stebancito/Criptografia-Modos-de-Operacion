
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Imagenes{
    public static void main(String[] args) throws IOException{
        
        BufferedImage imagen = ImageIO.read(
            new File("bird.jpg")
        );

        // Metodos de obtencion de 
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        System.out.println("Ancho: " + ancho);
        System.out.println("Alto: " + alto);

        int totalPixeles = ancho * alto;
        int pixel = 0;
        int pixel1 = 0;

        // getRGB devuelve el valor RGB del pixel en la posicion (x,y) como un entero
        pixel1 = imagen.getRGB(0, 0);
        System.out.printf("\nEl pixel (0,0) tiene el valor ARGB: %d", pixel1);

        // Descomponemos el valor RGB del pixel en sus componentes
        // Alpha es la transparencia esta en el primer octeto del numero entero
        int alpha = (pixel1 >> 24) & 0xff;
        // Red esta en el segundo octeto del numero entero
        int red = (pixel1 >> 16) & 0xff;
        // Green esta en el tercer octeto del numero entero
        int green = (pixel1 >> 8) & 0xff;
        // Blue esta en el cuarto octeto del numero entero
        int blue = (pixel1) & 0xff;

        // Recorremos primero filas y luego columnas para recorrer todos los pixeles de la imagen
        for(int y = 0; y < alto; y++){
            for(int x = 0; x < ancho; x++){
                pixel = imagen.getRGB(x, y);

                // Descomponemos el valor RGB del pixel en sus componentes
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = (pixel) & 0xff;

                int gris = (r + g + b)/3;

                int nuevoPixel = (255 << 24) | (gris << 16) | (gris << 8) | gris;

                // Metodo para establecer el valor RGB del pixel en la posicion (x,y)
                imagen.setRGB(x, y, nuevoPixel);
            }
        }

        ImageIO.write(imagen, "jpg", new File("resultado.jpg"));

        // Convertimos la imagen a un arreglo de bytes
        byte[] datos = arregloBytes(imagen);
        for (byte b : datos) {
            System.out.printf("%d ", b & 0xFF);
        }   
    }

    public static byte[] arregloBytes(BufferedImage imagen) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        // Creamos un arreglo de bytes para almacenar los valores RGB de cada pixel
        // El arreglo queda como [ R1, G1, B1, R2, G2, B2, ... , RN, GN, BN ]
        byte[] datos = new byte[ancho * alto * 3];
        int idx = 0;

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = imagen.getRGB(x, y);

                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;

                datos[idx++] = (byte) r;
                datos[idx++] = (byte) g;
                datos[idx++] = (byte) b;
            }
        }

        return datos;
    }
}