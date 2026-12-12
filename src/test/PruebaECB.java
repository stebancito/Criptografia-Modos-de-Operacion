package test;

import java.util.Arrays;
import algoritmoscifradores.AlgoritmoCifradoBloques;
import modosoperacion.ECB;

public class PruebaECB {

    private static int exitosas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {

        System.out.println("===== PRUEBAS DE ECB =====");

        // ==========================================
        // PRUEBAS DE FUNCIONAMIENTO
        // ==========================================

        probarECB(
            "Arreglo vacio",
            new byte[]{},
            4,
            new byte[]{4, 4, 4, 4}
        );

        probarECB(
            "Bloque incompleto de 2 bytes",
            new byte[]{10, 20},
            4,
            new byte[]{2, 2, 20, 10}
        );

        probarECB(
            "Bloque incompleto de 3 bytes",
            new byte[]{10, 20, 30},
            4,
            new byte[]{1, 30, 20, 10}
        );

        probarECB(
            "Bloque completo",
            new byte[]{10, 20, 30, 40},
            4,
            new byte[]{40, 30, 20, 10, 4, 4, 4, 4}
        );

        probarECB(
            "Multiples bloques",
            new byte[]{10, 20, 30, 40, 50, 60},
            4,
            new byte[]{40, 30, 20, 10, 2, 2, 60, 50}
        );

        probarECB(
            "Bytes negativos y ceros",
            new byte[]{-128, -1, 0},
            4,
            new byte[]{1, 0, -1, -128}
        );

        // ==========================================
        // DIFERENTES TAMANOS DE BLOQUE
        // ==========================================

        probarECB(
            "Bloques de 3 bytes - Hill",
            new byte[]{10, 20, 30, 40, 50},
            3,
            new byte[]{30, 20, 10, 1, 50, 40}
        );

        probarECB(
            "Bloques de 8 bytes - DES",
            new byte[]{10, 20, 30},
            8,
            new byte[]{5, 5, 5, 5, 5, 30, 20, 10}
        );

        probarECB(
            "Bloques de 16 bytes - AES",
            new byte[]{10, 20, 30},
            16,
            new byte[]{
                13, 13, 13, 13, 13, 13, 13,
                13, 13, 13, 13, 13, 13,
                30, 20, 10
            }
        );

        // ==========================================
        // PROPIEDADES DE ECB
        // ==========================================

        System.out.println("\n===== PROPIEDADES DE ECB =====");

        ejecutarPrueba(
            "Bloques identicos producen cifrados identicos",
            PruebaECB::probarBloquesIdenticos
        );

        ejecutarPrueba(
            "El IV no afecta el resultado",
            PruebaECB::probarIndependenciaIV
        );

        // ==========================================
        // VALIDACION DE ARGUMENTOS
        // ==========================================

        System.out.println("\n===== VALIDACION DE ARGUMENTOS =====");

        ECB ecb = new ECB(new AlgoritmoPrueba(4));

        probarExcepcion(
            "Cifrar datos nulos",
            IllegalArgumentException.class,
            () -> ecb.manejarCifrado(null, null)
        );

        probarExcepcion(
            "Descifrar datos nulos",
            IllegalArgumentException.class,
            () -> ecb.manejarDescifrado(null, null)
        );

        probarExcepcion(
            "Descifrar arreglo vacio",
            IllegalArgumentException.class,
            () -> ecb.manejarDescifrado(new byte[]{}, null)
        );

        probarExcepcion(
            "Longitud cifrada no multiplo del bloque",
            IllegalArgumentException.class,
            () -> ecb.manejarDescifrado(
                new byte[]{10, 20, 30, 40, 50, 60},
                null
            )
        );

        probarExcepcion(
            "Padding invalido",
            IllegalArgumentException.class,
            () -> ecb.manejarDescifrado(
                new byte[]{2, 3, 20, 10},
                null
            )
        );

        probarExcepcion(
            "Algoritmo nulo",
            IllegalArgumentException.class,
            () -> new ECB(null)
        );

        // ==========================================
        // ALGORITMOS DEFECTUOSOS
        // ==========================================

        System.out.println("\n===== ALGORITMOS DEFECTUOSOS =====");

        probarAlgoritmosDefectuosos();

        // ==========================================
        // RESUMEN
        // ==========================================

        System.out.println("\n===== RESUMEN =====");

        System.out.println(
            "Pruebas realizadas: " + (exitosas + fallidas)
        );

        System.out.println(
            "Pruebas exitosas: " + exitosas
        );

        System.out.println(
            "Pruebas fallidas: " + fallidas
        );

        if (fallidas > 0) {
            throw new AssertionError("Existen pruebas fallidas");
        }
    }

    // ==========================================
    // PRUEBAS DE CIFRADO Y DESCIFRADO
    // ==========================================

    private static void probarECB(
        String nombre,
        byte[] datos,
        int tamBloque,
        byte[] cifradoEsperado
    ) {

        ejecutarPrueba(nombre, () -> {

            AlgoritmoCifradoBloques algoritmo =
                new AlgoritmoPrueba(tamBloque);

            ECB ecb = new ECB(algoritmo);

            byte[] original =
                Arrays.copyOf(datos, datos.length);

            byte[] cifrado =
                ecb.manejarCifrado(datos, null);

            byte[] copiaCifrado =
                Arrays.copyOf(cifrado, cifrado.length);

            // Desciframos el resultado esperado para
            // probar el descifrado independientemente.
            byte[] recuperado =
                ecb.manejarDescifrado(cifradoEsperado.clone(), null);

            byte[] recuperadoCicloCompleto =
                ecb.manejarDescifrado(cifrado, null);

            System.out.println(
                "Tamano de bloque: " + tamBloque
            );

            System.out.println(
                "Original:   " + Arrays.toString(original)
            );

            System.out.println(
                "Esperado:   " + Arrays.toString(cifradoEsperado)
            );

            System.out.println(
                "Cifrado:    " + Arrays.toString(cifrado)
            );

            System.out.println(
                "Recuperado: " + Arrays.toString(recuperado)
            );

            comprobar(
                Arrays.equals(cifrado, cifradoEsperado),
                "Cifrado correcto"
            );

            comprobar(
                Arrays.equals(original, recuperado),
                "Descifrado independiente correcto"
            );

            comprobar(
                Arrays.equals(original, recuperadoCicloCompleto),
                "Ciclo completo correcto"
            );

            comprobar(
                Arrays.equals(original, datos),
                "Datos originales intactos"
            );

            comprobar(
                Arrays.equals(copiaCifrado, cifrado),
                "Datos cifrados intactos"
            );

            comprobar(
                cifrado.length % tamBloque == 0,
                "Longitud cifrada correcta"
            );
        });
    }

    // ==========================================
    // PROPIEDADES DE ECB
    // ==========================================

    private static void probarBloquesIdenticos() {

        ECB ecb = new ECB(new AlgoritmoPrueba(4));

        byte[] datos = {
            10, 20, 30, 40,
            10, 20, 30, 40
        };

        byte[] cifrado =
            ecb.manejarCifrado(datos, null);

        byte[] bloque1 =
            Arrays.copyOfRange(cifrado, 0, 4);

        byte[] bloque2 =
            Arrays.copyOfRange(cifrado, 4, 8);

        System.out.println(
            "Bloque 1: " + Arrays.toString(bloque1)
        );

        System.out.println(
            "Bloque 2: " + Arrays.toString(bloque2)
        );

        comprobar(
            Arrays.equals(bloque1, bloque2),
            "Bloques cifrados identicos"
        );
    }

    private static void probarIndependenciaIV() {

        ECB ecb = new ECB(new AlgoritmoPrueba(4));

        byte[] datos = {10, 20, 30, 40, 50};

        byte[] iv1 = {1, 2, 3, 4};
        byte[] iv2 = {5, 6, 7, 8};

        byte[] cifrado1 =
            ecb.manejarCifrado(datos, iv1);

        byte[] cifrado2 =
            ecb.manejarCifrado(datos, iv2);

        byte[] cifrado3 =
            ecb.manejarCifrado(datos, null);

        comprobar(
            Arrays.equals(cifrado1, cifrado2),
            "Diferentes IV producen el mismo cifrado"
        );

        comprobar(
            Arrays.equals(cifrado1, cifrado3),
            "Cifrado sin IV produce el mismo resultado"
        );

        comprobar(
            Arrays.equals(
                datos,
                ecb.manejarDescifrado(cifrado1, iv2)
            ),
            "El IV no afecta el descifrado"
        );
    }

    // ==========================================
    // ALGORITMOS DEFECTUOSOS
    // ==========================================

    private static void probarAlgoritmosDefectuosos() {

        AlgoritmoCifradoBloques algoritmoNulo =
            new AlgoritmoPrueba(4) {

                @Override
                public byte[] cifrarBloque(byte[] bloque) {
                    return null;
                }

                @Override
                public byte[] descifrarBloque(byte[] bloque) {
                    return null;
                }
            };

        ECB ecbNulo = new ECB(algoritmoNulo);

        probarExcepcion(
            "El cifrador devuelve null",
            IllegalStateException.class,
            () -> ecbNulo.manejarCifrado(
                new byte[]{10, 20}, null
            )
        );

        probarExcepcion(
            "El descifrador devuelve null",
            IllegalStateException.class,
            () -> ecbNulo.manejarDescifrado(
                new byte[]{10, 20, 30, 40}, null
            )
        );

        AlgoritmoCifradoBloques algoritmoLongitudIncorrecta =
            new AlgoritmoPrueba(4) {

                @Override
                public byte[] cifrarBloque(byte[] bloque) {
                    return new byte[3];
                }

                @Override
                public byte[] descifrarBloque(byte[] bloque) {
                    return new byte[3];
                }
            };

        ECB ecbLongitudIncorrecta =
            new ECB(algoritmoLongitudIncorrecta);

        probarExcepcion(
            "El cifrador devuelve longitud incorrecta",
            IllegalStateException.class,
            () -> ecbLongitudIncorrecta.manejarCifrado(
                new byte[]{10, 20}, null
            )
        );

        probarExcepcion(
            "El descifrador devuelve longitud incorrecta",
            IllegalStateException.class,
            () -> ecbLongitudIncorrecta.manejarDescifrado(
                new byte[]{10, 20, 30, 40}, null
            )
        );

        AlgoritmoCifradoBloques algoritmoTamanoInvalido =
            new AlgoritmoPrueba(4) {

                @Override
                public int obtenerTamanoBloque() {
                    return 0;
                }
            };

        ECB ecbTamanoInvalido =
            new ECB(algoritmoTamanoInvalido);

        probarExcepcion(
            "Cifrar con tamano de bloque invalido",
            IllegalStateException.class,
            () -> ecbTamanoInvalido.manejarCifrado(
                new byte[]{10, 20}, null
            )
        );

        probarExcepcion(
            "Descifrar con tamano de bloque invalido",
            IllegalStateException.class,
            () -> ecbTamanoInvalido.manejarDescifrado(
                new byte[]{10, 20, 30, 40}, null
            )
        );
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private static void comprobar(
        boolean condicion,
        String mensaje
    ) {

        if (!condicion) {
            throw new AssertionError(mensaje);
        }

        System.out.println("  [OK] " + mensaje);
    }

    private static void ejecutarPrueba(
        String nombre,
        Runnable prueba
    ) {

        System.out.println("\nPrueba: " + nombre);

        try {

            prueba.run();

            exitosas++;
            System.out.println("[OK] Prueba exitosa");

        } catch (Exception | AssertionError e) {

            fallidas++;

            System.out.println(
                "[ERROR] " + e.getClass().getSimpleName()
                + ": " + e.getMessage()
            );
        }
    }

    private static void probarExcepcion(
        String nombre,
        Class<? extends Exception> excepcionEsperada,
        Runnable operacion
    ) {

        ejecutarPrueba(nombre, () -> {

            try {
                operacion.run();

            } catch (Exception e) {

                comprobar(
                    excepcionEsperada.isInstance(e),
                    "Excepcion esperada: "
                    + excepcionEsperada.getSimpleName()
                    + " | Recibida: "
                    + e.getClass().getSimpleName()
                );

                return;
            }

            throw new AssertionError(
                "No se genero la excepcion esperada"
            );
        });
    }
}