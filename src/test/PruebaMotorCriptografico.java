package test;

import algoritmoscifradores.*;
import manejoarchivos.*;
import manejoimagenes.Imagenes;
import procesamiento.MotorCriptografico;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class PruebaMotorCriptografico {
    public static void main(String[] args) throws Exception {
        Path carpeta = Files.createTempDirectory("prueba-criptografia-");
        Path original = carpeta.resolve("original.png");
        Path cifrado = carpeta.resolve("original.enc");
        Path recuperado = carpeta.resolve("recuperado.png");

        BufferedImage imagen = new BufferedImage(3, 3, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                imagen.setRGB(x, y, (x * 100 << 16) | (y * 100 << 8) | 200);
            }
        }
        Imagenes.guardarImagen(imagen, original.toString());
        byte[] datosOriginales = Archivos.leerArchivo(original.toString());
        byte[] rgbOriginales = Imagenes.extraerRGB(imagen);

        AlgoritmoCifradoBloques[] algoritmos = {
            new HILL(GeneradorLlaves.generarLlaveHill()),
            new DES(GeneradorLlaves.generarLlaveDES()),
            new AES(GeneradorLlaves.generarLlaveAES(128))
        };
        for (AlgoritmoCifradoBloques algoritmo : algoritmos) {
            for (String modo : new String[]{"ECB", "CBC", "CFB"}) {
                ArchivoCifrado archivo = MotorCriptografico.cifrarArchivo(original.toString(), algoritmo, modo);
                GestorArchivoCifrado.guardar(cifrado.toString(), archivo);
                ArchivoCifrado cargado = GestorArchivoCifrado.cargar(cifrado.toString());
                byte[] datos = MotorCriptografico.descifrarArchivo(cargado, algoritmo);
                Archivos.guardarArchivo(recuperado.toString(), datos);
                if (!Arrays.equals(datosOriginales, Archivos.leerArchivo(recuperado.toString()))) {
                    throw new AssertionError("No se recuperó el archivo original");
                }
                var resultado = MotorCriptografico.demostrarRGB(imagen, algoritmo, modo);
                if (!resultado.hashesCoinciden() || !Arrays.equals(rgbOriginales,
                        Imagenes.extraerRGB(resultado.imagenRecuperada()))) {
                    throw new AssertionError("No se recuperaron los componentes RGB");
                }
                System.out.println(archivo.getAlgoritmo() + " + " + modo + ": OK archivo y RGB");
            }
        }
        System.out.println("Archivos de prueba: " + carpeta);
    }
}
