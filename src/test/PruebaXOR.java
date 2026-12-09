package test;

import java.util.Arrays;
import modosoperacion.XOR;

public class PruebaXOR {
    private static int exitosas, fallidas;

    public static void main(String[] args) {
        System.out.println("===== PRUEBAS DE XOR =====");
        prueba("XOR conocido", () -> verificar(
            XOR.aplicarXOR(new byte[]{10, 20, 30}, new byte[]{1, 2, 3}),
            new byte[]{11, 22, 29}));
        prueba("XOR con ceros", () -> verificar(
            XOR.aplicarXOR(new byte[]{10, 20, 30}, new byte[3]),
            new byte[]{10, 20, 30}));
        prueba("XOR consigo mismo", () -> verificar(
            XOR.aplicarXOR(new byte[]{10, 20, 30}, new byte[]{10, 20, 30}),
            new byte[3]));
        prueba("Bytes negativos", () -> verificar(
            XOR.aplicarXOR(new byte[]{-1, -128, 127}, new byte[]{1, -1, -1}),
            new byte[]{-2, 127, -128}));
        prueba("Reversibilidad y entradas intactas", () -> {
            byte[] a = {10, -20, 30}, b = {1, 2, -3};
            byte[] copiaA = a.clone(), copiaB = b.clone();
            byte[] x = XOR.aplicarXOR(a, b);
            verificar(XOR.aplicarXOR(x, b), copiaA);
            verificar(a, copiaA);
            verificar(b, copiaB);
            if (x == a || x == b) throw new AssertionError("El resultado debe ser independiente");
        });
        prueba("A nulo", () -> excepcion(() -> XOR.aplicarXOR(null, new byte[]{1})));
        prueba("B nulo", () -> excepcion(() -> XOR.aplicarXOR(new byte[]{1}, null)));
        prueba("Arreglos vacios", () -> excepcion(() -> XOR.aplicarXOR(new byte[0], new byte[0])));
        prueba("Longitudes distintas", () -> excepcion(() -> XOR.aplicarXOR(new byte[]{1, 2}, new byte[]{3})));
        resumen();
    }

    private static void verificar(byte[] obtenido, byte[] esperado) {
        if (!Arrays.equals(obtenido, esperado)) {
            throw new AssertionError("Esperado: " + Arrays.toString(esperado)
                + " | Obtenido: " + Arrays.toString(obtenido));
        }
    }

    private static void excepcion(Runnable operacion) {
        try { operacion.run(); }
        catch (IllegalArgumentException e) { return; }
        throw new AssertionError("Se esperaba IllegalArgumentException");
    }

    private static void prueba(String nombre, Runnable operacion) {
        try { operacion.run(); exitosas++; System.out.println("[OK] " + nombre); }
        catch (Exception | AssertionError e) {
            fallidas++; System.out.println("[ERROR] " + nombre + ": " + e);
        }
    }

    private static void resumen() {
        System.out.printf("%nRealizadas: %d | Exitosas: %d | Fallidas: %d%n", exitosas + fallidas, exitosas, fallidas);
        if (fallidas != 0) throw new AssertionError("Existen pruebas fallidas");
    }
}
