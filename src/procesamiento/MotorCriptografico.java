package procesamiento;

import algoritmoscifradores.AES;
import algoritmoscifradores.DES;
import algoritmoscifradores.HILL;
import algoritmoscifradores.AlgoritmoCifradoBloques;
import manejoarchivos.Archivos;
import manejoarchivos.ArchivoCifrado;
import manejoimagenes.Imagenes;
import modosoperacion.CBC;
import modosoperacion.CFB;
import modosoperacion.ECB;
import modosoperacion.ModoOperacion;
import modosoperacion.VectorInicializacion;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class MotorCriptografico {

    public static ArchivoCifrado cifrarArchivo(String ruta, AlgoritmoCifradoBloques algoritmo, String modo) throws IOException {
        
        // Creamos modo y algoritmo
        String nombreAlgoritmo = nombreAlgoritmo(algoritmo);
        modo = normalizarModo(modo);
        ModoOperacion operacion = crearModo(algoritmo, modo);

        // Leemos archivo 
        byte[] datos = Archivos.leerArchivo(ruta);
        if (datos.length == 0) {
            throw new IllegalArgumentException("El archivo está vacío");
        }
        
        // Calculamos Hash de imagen original
        byte[] hashOriginal = Hash.calcularSHA256(datos);

        // Generamos vector de inicialización
        byte[] iv = generarIV(algoritmo, modo);

        // Ciframos datos con el modo de oepración
        byte[] cifrado = operacion.manejarCifrado(datos, iv);

        return new ArchivoCifrado(nombreAlgoritmo, modo,
                new File(ruta).getName(), hashOriginal, iv, cifrado);
    }

    // Devuelve los bytes originales solo si el hash coincide.
    public static byte[] descifrarArchivo(ArchivoCifrado archivo, AlgoritmoCifradoBloques algoritmo) {
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo cifrado no puede ser nulo");
        }
        if (!archivo.getAlgoritmo().equals(nombreAlgoritmo(algoritmo))) {
            throw new IllegalArgumentException("El algoritmo no corresponde al archivo cifrado");
        }

        // Recuperamos parametros del cifrado del archivo
        String modo = archivo.getModoOperacion();
        ModoOperacion operacion = crearModo(algoritmo, modo);
        byte[] iv = modo.equals("ECB") ? null : archivo.getVectorInicializacion();
        byte[] datos = operacion.manejarDescifrado(archivo.getDatosCifrados(), iv);

        if (!Arrays.equals(archivo.getHashOriginal(), Hash.calcularSHA256(datos))) {
            throw new IllegalStateException("El SHA-256 no coincide. No se pudo verificar la recuperación");
        }
        return datos;
    }

    public static ResultadoRGB demostrarRGB(BufferedImage imagen, AlgoritmoCifradoBloques algoritmo, String modo) throws IOException {
        // Extraemos parametros de cifrado e imagen
        modo = normalizarModo(modo);
        ModoOperacion operacion = crearModo(algoritmo, modo);
        byte[] rgb = Imagenes.extraerRGB(imagen);
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        // Generar un IV nuevo e independiente
        byte[] iv = generarIV(algoritmo, modo);
        byte[] cifrado = operacion.manejarCifrado(rgb, iv);
        if (cifrado.length < rgb.length) {
            throw new IllegalStateException("Longitud cifrada insuficiente para la vista RGB");
        }

        // Recortar únicamente la copia destinada a la vista previa.
        byte[] vista = Arrays.copyOf(cifrado, rgb.length);
        BufferedImage imagenCifrada = Imagenes.reconstruirImagen(vista, ancho, alto);

        // Para descifrar se usa el arreglo COMPLETO y el IV de esta operación.
        byte[] recuperado = operacion.manejarDescifrado(cifrado, iv);
        BufferedImage imagenRecuperada = Imagenes.reconstruirImagen(recuperado, ancho, alto);
        boolean coinciden = Arrays.equals(Hash.calcularSHA256(rgb),
                Hash.calcularSHA256(Imagenes.extraerRGB(imagenRecuperada)));

        return new ResultadoRGB(imagenCifrada, imagenRecuperada, coinciden);
    }

    private static String normalizarModo(String modo) {
        if (modo == null || modo.isBlank()) {
            throw new IllegalArgumentException("Se requiere un modo de operación");
        }
        return modo.trim().toUpperCase();
    }

    private static ModoOperacion crearModo(AlgoritmoCifradoBloques algoritmo, String modo) {
        if (algoritmo == null) {
            throw new IllegalArgumentException("El algoritmo no puede ser nulo");
        }
        return switch (modo) {
            case "ECB" -> new ECB(algoritmo);
            case "CBC" -> new CBC(algoritmo);
            case "CFB" -> new CFB(algoritmo);
            default -> throw new IllegalArgumentException("Modo no válido: " + modo);
        };
    }

    private static byte[] generarIV(AlgoritmoCifradoBloques algoritmo, String modo) {
        return modo.equals("ECB") ? null :
                VectorInicializacion.generarIV(algoritmo.obtenerTamanoBloque());
    }

    private static String nombreAlgoritmo(AlgoritmoCifradoBloques algoritmo) {
        if (algoritmo instanceof AES) return "AES";
        if (algoritmo instanceof DES) return "DES";
        if (algoritmo instanceof HILL) return "HILL";
        throw new IllegalArgumentException("Algoritmo no soportado");
    }

    public record ResultadoRGB(BufferedImage imagenCifrada,
            BufferedImage imagenRecuperada, boolean hashesCoinciden) { }
}
