package procesamiento;

import algoritmoscifradores.AES;
import algoritmoscifradores.AlgoritmoCifradoBloques;
import algoritmoscifradores.AlgoritmoCifradoAsimetrico;
import algoritmoscifradores.RSA;
import algoritmoscifradores.DES;
import algoritmoscifradores.HILL;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import manejoarchivos.ArchivoCifrado;
import manejoarchivos.Archivos;
import manejoimagenes.Imagenes;
import modosoperacion.CBC;
import modosoperacion.CFB;
import modosoperacion.ECB;
import modosoperacion.ModoOperacion;
import modosoperacion.VectorInicializacion;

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

        return new ArchivoCifrado(nombreAlgoritmo, modo, new File(ruta).getName(), hashOriginal, iv, cifrado);
    }

    // Devuelve los bytes originales solo si el hash coincide.
    public static byte[] descifrarArchivo(ArchivoCifrado archivo, AlgoritmoCifradoBloques algoritmo) {
        
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo cifrado no puede ser nulo");
        }
        if (!archivo.getAlgoritmo().equals(nombreAlgoritmo(algoritmo))) {
            throw new IllegalArgumentException("El algoritmo no corresponde al archivo cifrado");
        }

        // Recuperamos parámetros del cifrado del archivo
        String modo = archivo.getModoOperacion();
        ModoOperacion operacion = crearModo(algoritmo, modo);
        byte[] iv = modo.equals("ECB") ? null : archivo.getVectorInicializacion();

        // Desciframos
        byte[] datos = operacion.manejarDescifrado(archivo.getDatosCifrados(), iv);

        verificarHash(archivo.getHashOriginal(), datos);
        return datos;
    }

    // RSA se procesa de forma independiente: no utiliza modo ni IV.
    public static ArchivoCifrado cifrarArchivo(String ruta, AlgoritmoCifradoAsimetrico algoritmo) throws IOException {
        validarAsimetrico(algoritmo);
        byte[] datos = Archivos.leerArchivo(ruta);
        byte[] hashOriginal = Hash.calcularSHA256(datos);
        byte[] cifrado = algoritmo.cifrar(datos);
        return new ArchivoCifrado("RSA", "NINGUNO", new File(ruta).getName(), hashOriginal, null, cifrado);
    }

    public static byte[] descifrarArchivo(ArchivoCifrado archivo, AlgoritmoCifradoAsimetrico algoritmo) {
        validarAsimetrico(algoritmo);
        if (archivo == null || !"RSA".equals(archivo.getAlgoritmo())) {
            throw new IllegalArgumentException("Se requiere un archivo cifrado con RSA");
        }
        byte[] datos = algoritmo.descifrar(archivo.getDatosCifrados());
        verificarHash(archivo.getHashOriginal(), datos);
        return datos;
    }

    public static ResultadoRGB demostrarRGB(BufferedImage imagen, AlgoritmoCifradoBloques algoritmo, String modo) throws IOException {
        modo = normalizarModo(modo);
        ModoOperacion operacion = crearModo(algoritmo, modo);
        byte[] rgb = Imagenes.extraerRGB(imagen);
        byte[] iv = generarIV(algoritmo, modo);
        byte[] cifrado = operacion.manejarCifrado(rgb, iv);
        byte[] recuperado = operacion.manejarDescifrado(cifrado, iv);
        return construirResultadoRGB(imagen, rgb, cifrado, recuperado);
    }

    public static ResultadoRGB demostrarRGB(BufferedImage imagen, AlgoritmoCifradoAsimetrico algoritmo) throws IOException {
        validarAsimetrico(algoritmo);
        byte[] rgb = Imagenes.extraerRGB(imagen);
        byte[] cifrado = algoritmo.cifrar(rgb);
        byte[] recuperado = algoritmo.descifrar(cifrado);
        return construirResultadoRGB(imagen, rgb, cifrado, recuperado);
    }

    private static ResultadoRGB construirResultadoRGB(BufferedImage imagen, byte[] rgb,
            byte[] cifrado, byte[] recuperado) throws IOException {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        if (cifrado.length < rgb.length) {
            throw new IllegalStateException("Longitud cifrada insuficiente para la vista RGB");
        }
        // La vista previa utiliza una copia. El descifrado usa todos los bytes.
        byte[] vista = Arrays.copyOf(cifrado, rgb.length);
        BufferedImage imagenCifrada = Imagenes.reconstruirImagen(vista, ancho, alto);
        BufferedImage imagenRecuperada = Imagenes.reconstruirImagen(recuperado, ancho, alto);
        boolean coinciden = Arrays.equals(Hash.calcularSHA256(rgb),
                Hash.calcularSHA256(Imagenes.extraerRGB(imagenRecuperada)));
        return new ResultadoRGB(imagenCifrada, imagenRecuperada, coinciden);
    }

    private static void validarAsimetrico(AlgoritmoCifradoAsimetrico algoritmo) {
        if (!(algoritmo instanceof RSA)) {
            throw new IllegalArgumentException("Algoritmo asimétrico no soportado");
        }
    }

    private static void verificarHash(byte[] hashOriginal, byte[] datos) {
        if (!Arrays.equals(hashOriginal, Hash.calcularSHA256(datos))) {
            throw new IllegalStateException("El SHA-256 no coincide. No se pudo verificar la recuperación");
        }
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
