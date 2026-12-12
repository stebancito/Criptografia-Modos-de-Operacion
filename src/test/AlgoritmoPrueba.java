package test;

import algoritmoscifradores.AlgoritmoCifradoBloques;

public class AlgoritmoPrueba implements AlgoritmoCifradoBloques {

    private final int tamBloque;

    public AlgoritmoPrueba(int tamBloque) {

        if (tamBloque < 1 || tamBloque > 255) {
            throw new IllegalArgumentException(
                "Tamano de bloque invalido"
            );
        }

        this.tamBloque = tamBloque;
    }

    @Override
    public int obtenerTamanoBloque() {
        return tamBloque;
    }

    @Override
    public byte[] cifrarBloque(byte[] bloque) {
        return invertirBloque(bloque);
    }

    @Override
    public byte[] descifrarBloque(byte[] bloque) {
        return invertirBloque(bloque);
    }

    private byte[] invertirBloque(byte[] bloque) {

        if (bloque == null || bloque.length != tamBloque) {
            throw new IllegalArgumentException(
                "Longitud del bloque incorrecta"
            );
        }

        byte[] resultado = new byte[tamBloque];

        for (int i = 0; i < tamBloque; i++) {
            resultado[i] = bloque[tamBloque - 1 - i];
        }

        return resultado;
    }
}