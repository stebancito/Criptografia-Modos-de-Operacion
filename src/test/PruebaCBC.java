package test;

import algoritmoscifradores.AlgoritmoCifradoBloques;
import java.util.Arrays;
import java.util.Random;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import modosoperacion.CBC;
import modosoperacion.VectorInicializacion;

public class PruebaCBC {
    private static int exitosas, fallidas;
    private static final byte[] IV = {1, 2, 3, 4};

    public static void main(String[] args) {
        System.out.println("===== PRUEBAS DE CBC =====");

        // Resultados conocidos con el AlgoritmoPrueba que invierte cada bloque.
        conocido("Arreglo vacio", new byte[0], new byte[]{0, 7, 6, 5});
        conocido("Bloque incompleto", new byte[]{10, 20}, new byte[]{6, 1, 22, 11});
        conocido("Bloque completo", new byte[]{10, 20, 30, 40},
            new byte[]{44, 29, 22, 11, 15, 18, 25, 40});
        conocido("Multiples bloques", new byte[]{10, 20, 30, 40, 50, 60},
            new byte[]{44, 29, 22, 11, 9, 20, 33, 30});
        conocido("Bloques repetidos y encadenamiento", new byte[]{10, 20, 30, 40, 10, 20, 30, 40},
            new byte[]{44, 29, 22, 11, 35, 8, 9, 38, 34, 13, 12, 39});
        conocido("Bytes negativos y ceros", new byte[]{-128, -1, 0},
            new byte[]{5, 3, -3, -127});

        // Diferentes longitudes y tamanos: datos deterministas para repetir pruebas.
        for (int tam : new int[]{1, 3, 8, 16, 255}) {
            prueba("Ciclo completo con bloque de " + tam + " bytes", () -> {
                CBC cbc = new CBC(new AlgoritmoPrueba(tam));
                byte[] iv = VectorInicializacion.generarIV(tam);
                for (int longitud : new int[]{0, 1, tam, tam + 1, 3 * tam + 2}) {
                    byte[] datos = new byte[longitud];
                    new Random(42L + longitud).nextBytes(datos);
                    ciclo(cbc, datos, iv, tam);
                }
            });
        }
        prueba("Arreglo largo (1 MiB + 3 bytes)", () -> {
            byte[] datos = new byte[1024 * 1024 + 3];
            new Random(42).nextBytes(datos);
            ciclo(new CBC(new AlgoritmoPrueba(16)), datos, new byte[16], 16);
        });

        // Propiedades del modo de operacion.
        prueba("Mismo IV y datos producen el mismo cifrado", () -> {
            CBC cbc = new CBC(new AlgoritmoPrueba(4));
            byte[] datos = {10, 20, 30, 40, 50, 60};
            igual(cbc.manejarCifrado(datos, IV.clone()), cbc.manejarCifrado(datos, IV.clone()), "Determinismo");
        });
        prueba("Distintos IV cambian el cifrado", () -> {
            CBC cbc = new CBC(new AlgoritmoPrueba(4));
            byte[] datos = {10, 20, 30, 40, 50, 60};
            byte[] a = cbc.manejarCifrado(datos, IV.clone());
            byte[] b = cbc.manejarCifrado(datos, new byte[]{0, 2, 3, 4});
            exigir(!Arrays.equals(Arrays.copyOf(a, 4), Arrays.copyOf(b, 4)), "El primer bloque debe cambiar");
        });
        prueba("IV incorrecto altera solamente el primer bloque", () -> {
            CBC cbc = new CBC(new AlgoritmoPrueba(4));
            byte[] datos = {10, 20, 30, 40, 50, 60};
            byte[] cifrado = cbc.manejarCifrado(datos, IV.clone());
            byte[] recuperado = cbc.manejarDescifrado(cifrado, new byte[]{0, 2, 3, 4});
            igual(recuperado, new byte[]{11, 20, 30, 40, 50, 60}, "Efecto del IV incorrecto");
        });
        prueba("Modificar P1 afecta los bloques cifrados siguientes", () -> {
            CBC cbc = new CBC(new AlgoritmoPrueba(4));
            byte[] a = {10, 20, 30, 40, 50, 60};
            byte[] b = a.clone(); b[0] ^= 1;
            byte[] ca = cbc.manejarCifrado(a, IV.clone()), cb = cbc.manejarCifrado(b, IV.clone());
            exigir(!Arrays.equals(Arrays.copyOfRange(ca, 4, 8), Arrays.copyOfRange(cb, 4, 8)), "El segundo bloque debe cambiar");
        });

        // Referencia independiente con AES del JDK, sin depender del AES del proyecto.
        prueba("Comparacion independiente con AES/CBC/PKCS5Padding del JDK", PruebaCBC::probarAES);

        CBC cbc = new CBC(new AlgoritmoPrueba(4));
        byte[] datos = {10, 20};
        byte[] cifradoValido = {6, 1, 22, 11};
        excepcion("Cifrar datos nulos", IllegalArgumentException.class, () -> cbc.manejarCifrado(null, IV.clone()));
        excepcion("Descifrar datos nulos", IllegalArgumentException.class, () -> cbc.manejarDescifrado(null, IV.clone()));
        excepcion("Descifrar datos vacios", IllegalArgumentException.class, () -> cbc.manejarDescifrado(new byte[0], IV.clone()));
        excepcion("Longitud cifrada no multiplo del bloque", IllegalArgumentException.class, () -> cbc.manejarDescifrado(new byte[6], IV.clone()));
        excepcion("Padding invalido", IllegalArgumentException.class, () -> cbc.manejarDescifrado(new byte[]{6, 0, 22, 11}, IV.clone()));
        excepcion("Algoritmo nulo", IllegalArgumentException.class, () -> new CBC(null));
        for (byte[] iv : new byte[][]{null, new byte[0], new byte[3], new byte[5]}) {
            String nombre = iv == null ? "nulo" : "de " + iv.length + " bytes";
            excepcion("Cifrar con IV " + nombre, IllegalArgumentException.class, () -> cbc.manejarCifrado(datos, iv));
            excepcion("Descifrar con IV " + nombre, IllegalArgumentException.class, () -> cbc.manejarDescifrado(cifradoValido, iv));
        }
        for (int tam : new int[]{0, -1, 256}) {
            CBC defectuoso = new CBC(new AlgoritmoPrueba(4) {
                @Override public int obtenerTamanoBloque() { return tam; }
            });
            excepcion("Cifrar con bloque invalido: " + tam, IllegalStateException.class, () -> defectuoso.manejarCifrado(datos, IV.clone()));
            excepcion("Descifrar con bloque invalido: " + tam, IllegalStateException.class, () -> defectuoso.manejarDescifrado(cifradoValido, IV.clone()));
        }
        for (int longitud : new int[]{-1, 0, 3, 5}) {
            CBC defectuoso = new CBC(new AlgoritmoPrueba(4) {
                private byte[] resultado() { return longitud < 0 ? null : new byte[longitud]; }
                @Override public byte[] cifrarBloque(byte[] bloque) { return resultado(); }
                @Override public byte[] descifrarBloque(byte[] bloque) { return resultado(); }
            });
            String nombre = longitud < 0 ? "null" : longitud + " bytes";
            excepcion("Cifrador devuelve " + nombre, IllegalStateException.class, () -> defectuoso.manejarCifrado(datos, IV.clone()));
            excepcion("Descifrador devuelve " + nombre, IllegalStateException.class, () -> defectuoso.manejarDescifrado(cifradoValido, IV.clone()));
        }

        System.out.printf("%nRealizadas: %d | Exitosas: %d | Fallidas: %d%n", exitosas + fallidas, exitosas, fallidas);
        if (fallidas != 0) throw new AssertionError("Existen pruebas fallidas");
    }

    private static void conocido(String nombre, byte[] datos, byte[] esperado) {
        prueba(nombre, () -> {
            CBC cbc = new CBC(new AlgoritmoPrueba(4));
            byte[] original = datos.clone(), iv = IV.clone();
            byte[] obtenido = cbc.manejarCifrado(datos, iv);
            System.out.println("  Original:   " + Arrays.toString(original));
            System.out.println("  IV:         " + Arrays.toString(iv));
            System.out.println("  Esperado:   " + Arrays.toString(esperado));
            System.out.println("  Cifrado:    " + Arrays.toString(obtenido));
            igual(obtenido, esperado, "Cifrado conocido");
            byte[] recuperado = cbc.manejarDescifrado(esperado.clone(), iv);
            System.out.println("  Recuperado: " + Arrays.toString(recuperado));
            igual(recuperado, original, "Descifrado independiente");
            igual(datos, original, "Datos originales intactos");
            igual(iv, IV, "IV intacto");
            ciclo(cbc, datos, iv, 4);
        });
    }

    private static void ciclo(CBC cbc, byte[] datos, byte[] iv, int tam) {
        byte[] original = datos.clone(), ivOriginal = iv.clone();
        byte[] cifrado = cbc.manejarCifrado(datos, iv);
        byte[] copiaCifrado = cifrado.clone();
        exigir(cifrado.length == datos.length + tam - datos.length % tam, "Longitud PKCS#7 incorrecta");
        igual(cbc.manejarDescifrado(cifrado, iv), original, "Ciclo completo");
        igual(datos, original, "Datos originales intactos");
        igual(cifrado, copiaCifrado, "Datos cifrados intactos");
        igual(iv, ivOriginal, "IV intacto");
    }

    private static void probarAES() throws Exception {
        byte[] clave = new byte[16], iv = new byte[16], datos = new byte[37];
        new Random(42).nextBytes(clave);
        new Random(43).nextBytes(iv);
        new Random(44).nextBytes(datos);
        SecretKeySpec llave = new SecretKeySpec(clave, "AES");
        AlgoritmoCifradoBloques aes = new AlgoritmoCifradoBloques() {
            @Override public int obtenerTamanoBloque() { return 16; }
            @Override public byte[] cifrarBloque(byte[] bloque) { return transformar(bloque, Cipher.ENCRYPT_MODE); }
            @Override public byte[] descifrarBloque(byte[] bloque) { return transformar(bloque, Cipher.DECRYPT_MODE); }
            private byte[] transformar(byte[] bloque, int modo) {
                try {
                    Cipher c = Cipher.getInstance("AES/ECB/NoPadding");
                    c.init(modo, llave);
                    return c.doFinal(bloque);
                } catch (Exception e) { throw new IllegalStateException(e); }
            }
        };
        Cipher referencia = Cipher.getInstance("AES/CBC/PKCS5Padding");
        referencia.init(Cipher.ENCRYPT_MODE, llave, new IvParameterSpec(iv));
        byte[] esperado = referencia.doFinal(datos);
        CBC cbc = new CBC(aes);
        igual(cbc.manejarCifrado(datos, iv), esperado, "Cifrado frente a JDK");
        igual(cbc.manejarDescifrado(esperado, iv), datos, "Descifrado frente a JDK");
        // Clave e IV deterministas exclusivamente para esta prueba reproducible.
    }

    private static void igual(byte[] obtenido, byte[] esperado, String mensaje) {
        exigir(Arrays.equals(obtenido, esperado), mensaje + " (los arreglos no coinciden)");
    }
    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
    @FunctionalInterface private interface Caso { void ejecutar() throws Exception; }
    private static void prueba(String nombre, Caso operacion) {
        try { operacion.ejecutar(); exitosas++; System.out.println("[OK] " + nombre); }
        catch (Exception | AssertionError e) {
            fallidas++; System.out.println("[ERROR] " + nombre + ": " + e);
        }
    }
    private static void excepcion(String nombre, Class<? extends Exception> tipo, Runnable operacion) {
        prueba(nombre, () -> {
            try { operacion.run(); }
            catch (Exception e) {
                exigir(tipo.isInstance(e), "Se esperaba " + tipo.getSimpleName() + ", se recibio " + e.getClass().getSimpleName());
                return;
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName());
        });
    }
}
