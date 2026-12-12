package test;

import algoritmoscifradores.AlgoritmoCifradoBloques;
import java.util.Arrays;
import java.util.Random;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import modosoperacion.CFB;
import modosoperacion.VectorInicializacion;

public class PruebaCFB {
    private static int exitosas, fallidas;
    private static final byte[] IV = {1, 2, 3, 4};

    public static void main(String[] args) {
        System.out.println("===== PRUEBAS DE CFB =====");
        // Resultados conocidos: el cifrador de prueba invierte los bytes.
        conocido("Arreglo vacio", new byte[0], new byte[0]);
        conocido("Un byte", new byte[]{10}, new byte[]{14});
        conocido("Bloque incompleto de 2 bytes", new byte[]{10, 20}, new byte[]{14, 23});
        conocido("Bloque incompleto de 3 bytes", new byte[]{10, 20, 30}, new byte[]{14, 23, 28});
        conocido("Bloque completo", new byte[]{10, 20, 30, 40}, new byte[]{14, 23, 28, 41});
        conocido("Multiples bloques con ultimo parcial", new byte[]{10, 20, 30, 40, 50, 60},
                new byte[]{14, 23, 28, 41, 27, 32});
        conocido("Bloques identicos y encadenamiento", new byte[]{10, 20, 30, 40, 10, 20, 30, 40},
                new byte[]{14, 23, 28, 41, 35, 8, 9, 38});
        conocido("Bytes negativos y ceros", new byte[]{-128, -1, 0}, new byte[]{-124, -4, 2});

        System.out.println("\n===== TAMANOS Y LONGITUDES =====");
        for (int tam : new int[]{1, 3, 4, 8, 16, 255, 256}) {
            prueba("Tamanos variables: bloque de " + tam + " bytes", () -> {
                // AlgoritmoPrueba limita el tamano a 255. CFB no tiene ese limite.
                AlgoritmoCifradoBloques algoritmo = tam <= 255 ? new AlgoritmoPrueba(tam) : soloCifrado(tam);
                CFB cfb = new CFB(algoritmo);
                byte[] iv = VectorInicializacion.generarIV(tam);
                for (int n : new int[]{0, 1, tam - 1, tam, tam + 1, 2 * tam, 3 * tam + 2}) {
                    byte[] datos = new byte[n];
                    new Random(42L + n).nextBytes(datos);
                    ciclo(cfb, datos, iv);
                }
            });
        }
        prueba("Arreglo largo (1 MiB + 3 bytes)", () -> {
            byte[] datos = new byte[1024 * 1024 + 3];
            new Random(42).nextBytes(datos);
            ciclo(new CFB(new AlgoritmoPrueba(16)), datos, new byte[16]);
        });

        System.out.println("\n===== PROPIEDADES DE CFB =====");
        prueba("Mismos datos e IV producen el mismo cifrado (solo para prueba)", () -> {
            CFB cfb = new CFB(new AlgoritmoPrueba(4));
            byte[] datos = {10, 20, 30, 40, 50, 60};
            igual(cfb.manejarCifrado(datos, IV.clone()), cfb.manejarCifrado(datos, IV.clone()), "Determinismo");
        });
        prueba("Cambiar el IV cambia el primer bloque cifrado", () -> {
            CFB cfb = new CFB(new AlgoritmoPrueba(4));
            byte[] datos = {10, 20, 30, 40, 50, 60};
            byte[] otroIV = {1, 2, 3, 5};
            byte[] a = cfb.manejarCifrado(datos, IV.clone());
            byte[] b = cfb.manejarCifrado(datos, otroIV);
            exigir(!Arrays.equals(Arrays.copyOf(a, 4), Arrays.copyOf(b, 4)), "El primer bloque debe cambiar");
        });
        prueba("IV incorrecto altera solo el primer bloque recuperado", () -> {
            CFB cfb = new CFB(new AlgoritmoPrueba(4));
            byte[] datos = {10, 20, 30, 40, 50, 60, 70, 80, 90};
            byte[] cifrado = cfb.manejarCifrado(datos, IV.clone());
            byte[] esperado = datos.clone(); esperado[0] ^= 1;
            igual(esperado, cfb.manejarDescifrado(cifrado, new byte[]{1, 2, 3, 5}), "Efecto del IV");
        });
        prueba("Cambiar P1 afecta el cifrado de P2 y P3", () -> {
            CFB cfb = new CFB(new AlgoritmoPrueba(4));
            byte[] a = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120};
            byte[] b = a.clone(); b[0] ^= 1;
            byte[] ca = cfb.manejarCifrado(a, IV.clone());
            byte[] cb = cfb.manejarCifrado(b, IV.clone());
            for (int i = 0; i < a.length; i += 4) {
                exigir(!Arrays.equals(Arrays.copyOfRange(ca, i, i + 4), Arrays.copyOfRange(cb, i, i + 4)), "Debe cambiar el bloque " + (i / 4 + 1));
            }
        });
        prueba("No se utiliza descifrarBloque y hay una llamada por bloque", () -> {
            int[] llamadas = {0};
            AlgoritmoCifradoBloques algoritmo = new AlgoritmoPrueba(4) {
                @Override public byte[] cifrarBloque(byte[] bloque) {
                    llamadas[0]++;
                    return super.cifrarBloque(bloque);
                }
                @Override public byte[] descifrarBloque(byte[] bloque) {
                    throw new AssertionError("CFB no debe invocar descifrarBloque");
                }
            };
            CFB cfb = new CFB(algoritmo);
            byte[] datos = {10, 20, 30, 40, 50, 60};
            byte[] cifrado = cfb.manejarCifrado(datos, IV.clone());
            exigir(llamadas[0] == 2, "Se esperan dos llamadas al cifrador durante el cifrado");
            igual(datos, cfb.manejarDescifrado(cifrado, IV.clone()), "Descifrado usando solo cifrarBloque");
            exigir(llamadas[0] == 4, "Se esperan dos llamadas adicionales durante el descifrado");
            cfb.manejarCifrado(new byte[0], IV.clone());
            cfb.manejarDescifrado(new byte[0], IV.clone());
            exigir(llamadas[0] == 4, "No se debe cifrar ningun bloque para datos vacios");
        });
        prueba("Comparacion con AES/CFB128/NoPadding del JDK", PruebaCFB::probarAES);

        System.out.println("\n===== VALIDACION DE ARGUMENTOS =====");
        CFB cfb = new CFB(new AlgoritmoPrueba(4));
        byte[] datos = {10, 20};
        byte[] cifrado = {14, 23};
        excepcion("Algoritmo nulo", IllegalArgumentException.class, () -> new CFB(null));
        excepcion("Cifrar datos nulos", IllegalArgumentException.class, () -> cfb.manejarCifrado(null, IV.clone()));
        excepcion("Descifrar datos nulos", IllegalArgumentException.class, () -> cfb.manejarDescifrado(null, IV.clone()));
        for (byte[] iv : new byte[][]{null, new byte[0], new byte[3], new byte[5]}) {
            String nombre = iv == null ? "nulo" : "de " + iv.length + " bytes";
            excepcion("Cifrar con IV " + nombre, IllegalArgumentException.class, () -> cfb.manejarCifrado(datos, iv));
            excepcion("Descifrar con IV " + nombre, IllegalArgumentException.class, () -> cfb.manejarDescifrado(cifrado, iv));
        }
        excepcion("Cifrar datos vacios con IV nulo", IllegalArgumentException.class, () -> cfb.manejarCifrado(new byte[0], null));
        excepcion("Descifrar datos vacios con IV nulo", IllegalArgumentException.class, () -> cfb.manejarDescifrado(new byte[0], null));

        System.out.println("\n===== ALGORITMOS DEFECTUOSOS =====");
        for (int tam : new int[]{0, -1}) {
            CFB defectuoso = new CFB(new AlgoritmoPrueba(4) {
                @Override public int obtenerTamanoBloque() { return tam; }
            });
            excepcion("Cifrar con bloque invalido: " + tam, IllegalStateException.class, () -> defectuoso.manejarCifrado(datos, IV.clone()));
            excepcion("Descifrar con bloque invalido: " + tam, IllegalStateException.class, () -> defectuoso.manejarDescifrado(cifrado, IV.clone()));
        }
        for (int tam : new int[]{-1, 0, 3, 5}) {
            CFB defectuoso = new CFB(new AlgoritmoPrueba(4) {
                @Override public byte[] cifrarBloque(byte[] bloque) { return tam == -1 ? null : new byte[tam]; }
            });
            String nombre = tam == -1 ? "null" : tam + " bytes";
            excepcion("Cifrar: cifrador devuelve " + nombre, IllegalStateException.class, () -> defectuoso.manejarCifrado(datos, IV.clone()));
            excepcion("Descifrar: cifrador devuelve " + nombre, IllegalStateException.class, () -> defectuoso.manejarDescifrado(cifrado, IV.clone()));
        }

        System.out.println("\n===== RESUMEN =====");
        System.out.println("Pruebas realizadas: " + (exitosas + fallidas));
        System.out.println("Pruebas exitosas: " + exitosas);
        System.out.println("Pruebas fallidas: " + fallidas);
        if (fallidas != 0) throw new AssertionError("Existen pruebas fallidas");
    }

    private static void conocido(String nombre, byte[] datos, byte[] esperado) {
        prueba(nombre, () -> {
            CFB cfb = new CFB(new AlgoritmoPrueba(4));
            byte[] original = datos.clone(), iv = IV.clone();
            byte[] cifrado = cfb.manejarCifrado(datos, iv);
            byte[] entradaDescifrado = esperado.clone();
            byte[] recuperado = cfb.manejarDescifrado(entradaDescifrado, iv);
            System.out.println("  Original:   " + Arrays.toString(original));
            System.out.println("  Esperado:   " + Arrays.toString(esperado));
            System.out.println("  Cifrado:    " + Arrays.toString(cifrado));
            System.out.println("  Recuperado: " + Arrays.toString(recuperado));
            igual(esperado, cifrado, "Cifrado conocido");
            igual(original, recuperado, "Descifrado independiente");
            igual(esperado, entradaDescifrado, "Entrada cifrada intacta");
            igual(original, datos, "Datos originales intactos");
            igual(IV, iv, "IV intacto");
            ciclo(cfb, datos, iv);
        });
    }

    private static void ciclo(CFB cfb, byte[] datos, byte[] iv) {
        byte[] original = datos.clone(), ivOriginal = iv.clone();
        byte[] cifrado = cfb.manejarCifrado(datos, iv);
        exigir(cifrado.length == original.length, "CFB debe conservar la longitud sin padding");
        igual(original, datos, "Datos originales intactos tras cifrar");
        igual(ivOriginal, iv, "IV intacto tras cifrar");
        byte[] copia = cifrado.clone();
        byte[] recuperado = cfb.manejarDescifrado(cifrado, iv);
        igual(original, recuperado, "Ciclo completo");
        igual(copia, cifrado, "Cifrado intacto tras descifrar");
        igual(ivOriginal, iv, "IV intacto tras descifrar");
    }

    // Cifrador ficticio sin la restriccion de PKCS#7 y sin funcion inversa.
    private static AlgoritmoCifradoBloques soloCifrado(int tam) {
        return new AlgoritmoCifradoBloques() {
            public int obtenerTamanoBloque() { return tam; }
            public byte[] cifrarBloque(byte[] bloque) {
                exigir(bloque.length == tam, "Longitud del bloque");
                byte[] salida = new byte[tam];
                for (int i = 0; i < tam; i++) salida[i] = bloque[tam - 1 - i];
                return salida;
            }
            public byte[] descifrarBloque(byte[] bloque) { throw new AssertionError("CFB no debe descifrar bloques"); }
        };
    }

    private static void probarAES() throws Exception {
        // Clave e IV fijos exclusivamente para pruebas reproducibles.
        byte[] clave = new byte[16], iv = new byte[16];
        new Random(101).nextBytes(clave);
        new Random(202).nextBytes(iv);
        SecretKeySpec llave = new SecretKeySpec(clave, "AES");
        Cipher bloqueAES = Cipher.getInstance("AES/ECB/NoPadding");
        bloqueAES.init(Cipher.ENCRYPT_MODE, llave);
        CFB cfb = new CFB(new AlgoritmoCifradoBloques() {
            public int obtenerTamanoBloque() { return 16; }
            public byte[] cifrarBloque(byte[] bloque) {
                try { return bloqueAES.doFinal(bloque); }
                catch (Exception e) { throw new IllegalStateException(e); }
            }
            public byte[] descifrarBloque(byte[] bloque) { throw new AssertionError("CFB no debe descifrar bloques"); }
        });
        for (int n : new int[]{0, 1, 15, 16, 17, 31, 32, 33, 1003}) {
            byte[] datos = new byte[n];
            new Random(303L + n).nextBytes(datos);
            Cipher referencia = Cipher.getInstance("AES/CFB128/NoPadding");
            referencia.init(Cipher.ENCRYPT_MODE, llave, new IvParameterSpec(iv));
            byte[] esperado = referencia.doFinal(datos);
            byte[] cifrado = cfb.manejarCifrado(datos, iv.clone());
            igual(esperado, cifrado, "Cifrado AES de " + n + " bytes");
            igual(datos, cfb.manejarDescifrado(esperado.clone(), iv.clone()), "Descifrado AES independiente de " + n + " bytes");
            referencia.init(Cipher.DECRYPT_MODE, llave, new IvParameterSpec(iv));
            igual(datos, referencia.doFinal(cifrado), "Interoperabilidad AES de " + n + " bytes");
        }
    }

    @FunctionalInterface
    private interface Accion { void ejecutar() throws Exception; }

    private static void prueba(String nombre, Accion accion) {
        System.out.println("\nPrueba: " + nombre);
        try {
            accion.ejecutar(); exitosas++;
            System.out.println("[OK] Prueba exitosa");
        } catch (Exception | AssertionError e) {
            fallidas++;
            System.out.println("[ERROR] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static void excepcion(String nombre, Class<? extends Exception> tipo, Accion accion) {
        prueba(nombre, () -> {
            try { accion.ejecutar(); }
            catch (Exception e) {
                exigir(tipo.isInstance(e), "Esperada " + tipo.getSimpleName() + ", recibida " + e.getClass().getSimpleName());
                return;
            }
            throw new AssertionError("No se genero la excepcion esperada: " + tipo.getSimpleName());
        });
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static void igual(byte[] esperado, byte[] real, String mensaje) {
        exigir(Arrays.equals(esperado, real), mensaje);
    }
}
