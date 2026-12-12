package manejoarchivos;

import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class GestorArchivoCifrado {

    public static void guardar(String ruta, ArchivoCifrado archivo) throws IOException {
        validarRuta(ruta);
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo cifrado no puede ser nulo");
        }

        try (DataOutputStream salida = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(ruta)))) {
            salida.writeUTF(archivo.getAlgoritmo());
            salida.writeUTF(archivo.getModoOperacion());
            salida.writeUTF(archivo.getNombreOriginal());
            salida.write(archivo.getHashOriginal());

            byte[] iv = archivo.getVectorInicializacion();
            salida.writeInt(iv.length);
            salida.write(iv);

            byte[] datos = archivo.getDatosCifrados();
            salida.writeInt(datos.length);
            salida.write(datos);
        }
    }

    public static ArchivoCifrado cargar(String ruta) throws IOException {
        validarRuta(ruta);

        // Sin un buffer de lectura intermedio para consultar la posición real del archivo
        try (FileInputStream archivo = new FileInputStream(ruta);
            DataInputStream entrada = new DataInputStream(archivo)) {
            String algoritmo = entrada.readUTF();
            String modoOperacion = entrada.readUTF();
            String nombreOriginal = entrada.readUTF();

            byte[] hash = new byte[32];
            entrada.readFully(hash);

            // Leer el IV
            int longitudIV = entrada.readInt();
            if (longitudIV != ArchivoCifrado.longitudIVEsperada(algoritmo, modoOperacion)) {
                throw new IOException("Longitud del IV incorrecta");
            }
            byte[] iv = new byte[longitudIV];
            entrada.readFully(iv);

            int longitudDatos = entrada.readInt();

            // cuántos bytes faltan por leer desde la posición actual hasta el final del archivo
            long restantes = archivo.getChannel().size() - archivo.getChannel().position();

            // Los datos cifrados son el último campo del archivo
            if (longitudDatos <= 0 || longitudDatos != restantes) {
                throw new IOException("Longitud de los datos cifrados incorrecta");
            }
            byte[] datosCifrados = new byte[longitudDatos];
            entrada.readFully(datosCifrados);
            if (entrada.read() != -1) {
                throw new IOException("El archivo contiene datos adicionales inesperados");
            }

            return new ArchivoCifrado(algoritmo, modoOperacion, nombreOriginal, hash, iv, datosCifrados);
        } catch (IllegalArgumentException e) {
            throw new IOException("El contenido del archivo cifrado no es válido", e);
        }
    }

    private static void validarRuta(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            throw new IllegalArgumentException("La ruta no puede ser nula o vacía");
        }
    }
}
