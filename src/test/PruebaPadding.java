package test;

import java.util.Arrays;
import modosoperacion.Padding;

public class PruebaPadding {

    private static int exitosas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {

        System.out.println("===== PRUEBAS PKCS#7 =====");

        probarPadding(
            "Bloque incompleto",
            new byte[]{10, 20, 30},
            4,
            new byte[]{10, 20, 30, 1}
        );

        probarPadding(
            "Bloque completo",
            new byte[]{10, 20, 30, 40},
            4,
            new byte[]{10, 20, 30, 40, 4, 4, 4, 4}
        );

        probarPadding(
            "Arreglo vacio",
            new byte[]{},
            4,
            new byte[]{4, 4, 4, 4}
        );

        probarPadding(
            "Multiples bloques",
            new byte[]{10, 20, 30, 40, 50, 60},
            4,
            new byte[]{10, 20, 30, 40, 50, 60, 2, 2}
        );

        probarPadding(
            "Datos terminados en ceros",
            new byte[]{10, 20, 0},
            4,
            new byte[]{10, 20, 0, 1}
        );

        probarPadding(
            "Bytes negativos",
            new byte[]{-128, -1, 0},
            4,
            new byte[]{-128, -1, 0, 1}
        );

        probarPadding(
            "Tamano de bloque DES",
            new byte[]{10, 20, 30},
            8,
            new byte[]{10, 20, 30, 5, 5, 5, 5, 5}
        );

        probarPadding(
            "Tamano de bloque AES",
            new byte[]{10, 20, 30},
            16,
            new byte[]{
                10, 20, 30,
                13, 13, 13, 13, 13, 13, 13,
                13, 13, 13, 13, 13, 13
            }
        );

        byte[] esperado = new byte[255];
        Arrays.fill(esperado, (byte) 255);

        probarPadding(
            "Tamano maximo de bloque",
            new byte[]{},
            255,
            esperado
        );

        System.out.println("\n===== PRUEBAS DE VALIDACION =====");

        probarExcepcion("Arreglo nulo",
            () -> Padding.generarPadding(null, 4));

        probarExcepcion("Tamano de bloque cero",
            () -> Padding.generarPadding(new byte[]{10}, 0));

        probarExcepcion("Tamano de bloque negativo",
            () -> Padding.generarPadding(new byte[]{10}, -1));

        probarExcepcion("Tamano de bloque superior a 255",
            () -> Padding.generarPadding(new byte[]{10}, 256));

        probarExcepcion("Padding inconsistente",
            () -> Padding.eliminarPadding(
                new byte[]{10, 20, 3, 2}, 4));

        probarExcepcion("Padding con valor cero",
            () -> Padding.eliminarPadding(
                new byte[]{10, 20, 30, 0}, 4));

        probarExcepcion("Padding superior al bloque",
            () -> Padding.eliminarPadding(
                new byte[]{10, 20, 30, 5}, 4));

        probarExcepcion("Longitud no multiplo del bloque",
            () -> Padding.eliminarPadding(
                new byte[]{10, 20, 1}, 4));

        probarExcepcion("Eliminar padding de arreglo vacio",
            () -> Padding.eliminarPadding(new byte[]{}, 4));

        probarExcepcion("Eliminar padding de arreglo nulo",
            () -> Padding.eliminarPadding(null, 4));

        System.out.println("\n===== RESUMEN =====");
        System.out.println("Pruebas realizadas: "
            + (exitosas + fallidas));
        System.out.println("Pruebas exitosas: " + exitosas);
        System.out.println("Pruebas fallidas: " + fallidas);

        if (fallidas > 0) {
            throw new AssertionError("Existen pruebas fallidas");
        }
    }

    private static void probarPadding(
        String nombre,
        byte[] datos,
        int tamBloque,
        byte[] esperado
    ) {

        System.out.println("\nPrueba: " + nombre);

        byte[] original = Arrays.copyOf(datos, datos.length);

        try {
            byte[] resultado =
                Padding.generarPadding(datos, tamBloque);

            byte[] recuperado =
                Padding.eliminarPadding(resultado, tamBloque);

            boolean paddingCorrecto =
                Arrays.equals(resultado, esperado);

            boolean recuperacionCorrecta =
                Arrays.equals(original, recuperado);

            boolean originalIntacto =
                Arrays.equals(original, datos);

            System.out.println("Original:   "
                + Arrays.toString(original));

            System.out.println("Esperado:   "
                + Arrays.toString(esperado));

            System.out.println("Resultado:  "
                + Arrays.toString(resultado));

            System.out.println("Recuperado: "
                + Arrays.toString(recuperado));

            System.out.println("Padding correcto: "
                + paddingCorrecto);

            System.out.println("Recuperacion correcta: "
                + recuperacionCorrecta);

            System.out.println("Original intacto: "
                + originalIntacto);

            registrarResultado(
                paddingCorrecto
                && recuperacionCorrecta
                && originalIntacto
            );

        } catch (Exception e) {
            System.out.println("Excepcion inesperada: "
                + e.getMessage());

            registrarResultado(false);
        }
    }

    private static void probarExcepcion(
        String nombre,
        Runnable operacion
    ) {

        System.out.println("\nPrueba: " + nombre);

        try {
            operacion.run();

            System.out.println("No se genero la excepcion");
            registrarResultado(false);

        } catch (IllegalArgumentException e) {

            System.out.println("Excepcion esperada: "
                + e.getMessage());

            registrarResultado(true);

        } catch (Exception e) {

            System.out.println("Tipo de excepcion incorrecto: "
                + e.getClass().getSimpleName());

            registrarResultado(false);
        }
    }

    private static void registrarResultado(boolean correcto) {

        if (correcto) {
            exitosas++;
            System.out.println("[OK] Prueba exitosa");
        } else {
            fallidas++;
            System.out.println("[ERROR] Prueba fallida");
        }
    }
}