package test;

import java.util.Arrays;
import modosoperacion.VectorInicializacion;

public class PruebaVectorInicializacion {
    private static int exitosas, fallidas;

    public static void main(String[] args) {
        System.out.println("===== PRUEBAS DE VECTOR DE INICIALIZACION =====");
        for (int tam : new int[]{1, 3, 8, 16, 32}) {
            prueba("Generar y validar IV de " + tam + " bytes", () -> {
                byte[] iv = VectorInicializacion.generarIV(tam);
                if (iv == null || iv.length != tam) throw new AssertionError("Longitud incorrecta");
                VectorInicializacion.validarIV(iv, tam);
            });
        }
        prueba("Generar IV de longitud cero", () -> excepcion(() -> VectorInicializacion.generarIV(0)));
        prueba("Generar IV de longitud negativa", () -> excepcion(() -> VectorInicializacion.generarIV(-1)));
        prueba("IV nulo", () -> excepcion(() -> VectorInicializacion.validarIV(null, 4)));
        prueba("IV vacio", () -> excepcion(() -> VectorInicializacion.validarIV(new byte[0], 4)));
        prueba("IV demasiado corto", () -> excepcion(() -> VectorInicializacion.validarIV(new byte[3], 4)));
        prueba("IV demasiado largo", () -> excepcion(() -> VectorInicializacion.validarIV(new byte[5], 4)));
        prueba("Validar con bloque cero", () -> excepcion(() -> VectorInicializacion.validarIV(new byte[0], 0)));
        prueba("Validar con bloque negativo", () -> excepcion(() -> VectorInicializacion.validarIV(new byte[4], -1)));
        prueba("Validacion estructural de IV con ceros", () -> VectorInicializacion.validarIV(new byte[4], 4));
        prueba("Arreglos independientes", () -> {
            byte[] primero = VectorInicializacion.generarIV(16);
            byte[] copia = primero.clone();
            byte[] segundo = VectorInicializacion.generarIV(16);
            if (primero == segundo || !Arrays.equals(primero, copia)) {
                throw new AssertionError("La segunda llamada altero o reutilizo el arreglo anterior");
            }
            // Observacion, no prueba de seguridad ni exigencia de unicidad absoluta.
            System.out.println("  IV de ejemplo 1: " + Arrays.toString(primero));
            System.out.println("  IV de ejemplo 2: " + Arrays.toString(segundo));
            System.out.println("  Coinciden: " + Arrays.equals(primero, segundo));
        });
        System.out.printf("%nRealizadas: %d | Exitosas: %d | Fallidas: %d%n", exitosas + fallidas, exitosas, fallidas);
        if (fallidas != 0) throw new AssertionError("Existen pruebas fallidas");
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
}
