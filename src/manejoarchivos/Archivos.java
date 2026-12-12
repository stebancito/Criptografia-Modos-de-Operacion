package manejoarchivos;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;

public class Archivos {
    public static byte[] leerArchivo(String ruta) throws IOException {
        if(ruta == null || ruta.isBlank()){
            throw new IllegalArgumentException("La ruta del archivo no puede ser nula o vacía");
        }

        File archivo = new File(ruta);
        if(!archivo.exists() || !archivo.isFile()){ 
            throw new FileNotFoundException("El archivo no existe: " + ruta);
        }

        return Files.readAllBytes(archivo.toPath());

    }    

    public static void guardarArchivo(String ruta, byte[] datos) throws IOException {
        if(ruta == null || ruta.isBlank()){
            throw new IllegalArgumentException("La ruta del archivo no puede ser nula o vacía");
        }
        if(datos == null){
            throw new IllegalArgumentException("Los datos a guardar no pueden ser nulos");
        }

        File archivo = new File(ruta);
        Files.write(archivo.toPath(), datos);
      
    }

    public static long obtenerTamano(String ruta) throws IOException {
        if(ruta == null || ruta.isBlank()){
            throw new IllegalArgumentException("La ruta del archivo no puede ser nula o vacía");
        }

        File archivo = new File(ruta);
        if(!archivo.exists() || !archivo.isFile()){ 
            throw new FileNotFoundException("El archivo no existe: " + ruta);
        }
        return Files.size(archivo.toPath());
    }
}
