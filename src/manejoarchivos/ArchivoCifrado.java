package manejoarchivos;

public class ArchivoCifrado {
    private final String algoritmo;
    private final String modoOperacion;
    private final String nombreOriginal;
    private final byte[] hashOriginal;
    private final byte[] vectorInicializacion;
    private final byte[] datosCifrados;

    public ArchivoCifrado(String algoritmo, String modoOperacion,String nombreOriginal, byte[] hashOriginal,byte[] vectorInicializacion, byte[] datosCifrados) {
        
        algoritmo = normalizar(algoritmo, "algoritmo");
        modoOperacion = normalizar(modoOperacion, "modo de operación");
        int longitudIV = longitudIVEsperada(algoritmo, modoOperacion);

        if (nombreOriginal == null || nombreOriginal.isBlank()
                || nombreOriginal.equals(".") || nombreOriginal.equals("..")
                || nombreOriginal.contains("/") || nombreOriginal.contains("\\")
                || nombreOriginal.contains(":") || nombreOriginal.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Se requiere un nombre de archivo, no una ruta");
        }
        if (hashOriginal == null || hashOriginal.length != 32) {
            throw new IllegalArgumentException("El hash SHA-256 debe contener exactamente 32 bytes");
        }

        // ECB y RSA no necesitan IV. Internamente se representa con un arreglo vacío.
        if (vectorInicializacion == null && longitudIV == 0) {
            vectorInicializacion = new byte[0];
        }
        if (vectorInicializacion == null || vectorInicializacion.length != longitudIV) {
            throw new IllegalArgumentException("El IV debe contener " + longitudIV + " bytes");
        }
        if (datosCifrados == null || datosCifrados.length == 0) {
            throw new IllegalArgumentException("Los datos cifrados no pueden ser nulos o vacíos");
        }

        this.algoritmo = algoritmo;
        this.modoOperacion = modoOperacion;
        this.nombreOriginal = nombreOriginal;
        this.hashOriginal = hashOriginal.clone();
        this.vectorInicializacion = vectorInicializacion.clone();
        this.datosCifrados = datosCifrados.clone();
    }

    private static String normalizar(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede ser nulo o vacío");
        }
        return valor.trim().toUpperCase();
    }

    static int longitudIVEsperada(String algoritmo, String modoOperacion) {
        int tamBloque = switch (algoritmo) {
            case "HILL" -> 3;
            case "DES" -> 8;
            case "AES" -> 16;
            case "RSA" -> 0;
            default -> throw new IllegalArgumentException("Algoritmo no válido: " + algoritmo);
        };

        if (algoritmo.equals("RSA")) {
            if (!modoOperacion.equals("NINGUNO")) {
                throw new IllegalArgumentException("RSA no utiliza modos de operación");
            }
            return 0;
        }
        
        return switch (modoOperacion) {
            case "ECB" -> 0;
            case "CBC", "CFB" -> tamBloque;
            default -> throw new IllegalArgumentException("Modo de operación no válido: " + modoOperacion);
        };
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public String getModoOperacion() {
        return modoOperacion;
    }

    public String getNombreOriginal() {
        return nombreOriginal;
    }

    public byte[] getHashOriginal() {
        return hashOriginal.clone();
    }

    public byte[] getVectorInicializacion() {
        return vectorInicializacion.clone();
    }

    public byte[] getDatosCifrados() {
        return datosCifrados.clone();
    }
}
