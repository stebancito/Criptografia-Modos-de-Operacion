package algoritmoscifradores;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.SecureRandom;

/** RSA matemático para fines académicos. No utiliza OAEP ni ofrece seguridad real. */
public class RSA implements AlgoritmoCifradoAsimetrico {

    private static final SecureRandom aleatorio = new SecureRandom();
    private static final BigInteger EXPONENTE_PUBLICO = BigInteger.valueOf(65537);
    private final BigInteger[] llavePublica;
    private final BigInteger[] llavePrivada;

    // Se puede configurar únicamente la llave necesaria para cada operación.
    public RSA(BigInteger[] llavePublica, BigInteger[] llavePrivada) {
        if (llavePublica == null && llavePrivada == null) {
            throw new IllegalArgumentException("Se requiere al menos una llave RSA");
        }
        if (llavePublica != null) validarLlave(llavePublica);
        if (llavePrivada != null) validarLlave(llavePrivada);
        if (llavePublica != null && llavePrivada != null
                && !llavePublica[1].equals(llavePrivada[1])) {
            throw new IllegalArgumentException("Las llaves RSA deben compartir el mismo módulo");
        }
        this.llavePublica = llavePublica == null ? null : llavePublica.clone();
        this.llavePrivada = llavePrivada == null ? null : llavePrivada.clone();
    }

    public static class ParLlaves {
        public BigInteger p;
        public BigInteger q;
        public BigInteger phi;
        public BigInteger[] publica;
        public BigInteger[] privada;
    }

    // Los bits corresponden a cada primo, no al módulo n.
    public static BigInteger generarPrimo(int bits) {
        if (bits < 3) throw new IllegalArgumentException("El primo debe tener al menos 3 bits");
        return BigInteger.probablePrime(bits, aleatorio);
    }

    public static BigInteger[] generarPrimos(int bits) {
        BigInteger p = generarPrimo(bits);
        BigInteger q;
        do {
            q = generarPrimo(bits);
        } while (p.equals(q));
        return new BigInteger[]{p, q};
    }

    public static BigInteger calcularModulo(BigInteger p, BigInteger q) {
        return p.multiply(q);
    }

    public static BigInteger calcularPhi(BigInteger p, BigInteger q) {
        return p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
    }

    public static BigInteger generarExponentePublico(BigInteger phi) {
        if (phi == null || phi.compareTo(BigInteger.valueOf(3)) <= 0) {
            throw new IllegalArgumentException("Phi debe ser mayor que 3");
        }
        // 65537 evita exponenciaciones públicas innecesariamente costosas.
        if (EXPONENTE_PUBLICO.compareTo(phi) < 0
                && EXPONENTE_PUBLICO.gcd(phi).equals(BigInteger.ONE)) {
            return EXPONENTE_PUBLICO;
        }
        // Alternativa para los ejemplos matemáticos con primos pequeños.
        BigInteger e = BigInteger.valueOf(3);
        while (e.compareTo(phi) < 0) {
            if (e.gcd(phi).equals(BigInteger.ONE)) return e;
            e = e.add(BigInteger.TWO);
        }
        throw new IllegalArgumentException("No se encontró un exponente público válido");
    }

    public static BigInteger generarExponentePrivado(BigInteger e, BigInteger phi) {
        return e.modInverse(phi);
    }

    public static BigInteger[] generarLlavePublica(BigInteger e, BigInteger n) {
        return new BigInteger[]{e, n};
    }

    public static BigInteger[] generarLlavePrivada(BigInteger d, BigInteger n) {
        return new BigInteger[]{d, n};
    }

    public static ParLlaves generarParLlaves(int bits) {
        BigInteger[] primos;
        BigInteger phi;
        do {
            primos = generarPrimos(bits);
            phi = calcularPhi(primos[0], primos[1]);
        } while (phi.compareTo(EXPONENTE_PUBLICO) > 0
                && !EXPONENTE_PUBLICO.gcd(phi).equals(BigInteger.ONE));

        BigInteger p = primos[0];
        BigInteger q = primos[1];
        BigInteger n = calcularModulo(p, q);
        BigInteger e = generarExponentePublico(phi);
        BigInteger d = generarExponentePrivado(e, phi);

        ParLlaves resultado = new ParLlaves();
        resultado.p = p;
        resultado.q = q;
        resultado.phi = phi;
        resultado.publica = generarLlavePublica(e, n);
        resultado.privada = generarLlavePrivada(d, n);
        return resultado;
    }

    // Conservamos las operaciones matemáticas originales: m^e mod n y c^d mod n.
    public static BigInteger cifrar(BigInteger mensaje, BigInteger[] llavePublica) {
        validarLlave(llavePublica);
        BigInteger n = llavePublica[1];
        if (mensaje == null || mensaje.signum() < 0 || mensaje.compareTo(n) >= 0) {
            throw new IllegalArgumentException("El mensaje debe estar entre 0 y n-1");
        }
        return mensaje.modPow(llavePublica[0], n);
    }

    public static BigInteger descifrar(BigInteger cifrado, BigInteger[] llavePrivada) {
        validarLlave(llavePrivada);
        BigInteger n = llavePrivada[1];
        if (cifrado == null || cifrado.signum() < 0 || cifrado.compareTo(n) >= 0) {
            throw new IllegalArgumentException("El cifrado debe estar entre 0 y n-1");
        }
        return cifrado.modPow(llavePrivada[0], n);
    }

    @Override
    public byte[] cifrar(byte[] datos) {
        validarDatos(datos);
        if (llavePublica == null) throw new IllegalArgumentException("Se requiere la llave pública RSA");
        int tamOriginal = tamanoFragmento(llavePublica[1]);
        int tamCifrado = tamanoCifrado(llavePublica[1]);
        long bloques = (datos.length + (long) tamOriginal - 1) / tamOriginal;
        if (bloques * tamCifrado > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Los datos son demasiado grandes");
        }
        byte[] resultado = new byte[(int) (bloques * tamCifrado)];
        int salida = 0;
        for (int i = 0; i < datos.length;) {
            int longitud = Math.min(tamOriginal, datos.length - i);
            byte[] fragmento = new byte[longitud + 1];
            // Marcador de formato: conserva los ceros iniciales y el último fragmento.
            // No es padding criptográfico ni sustituye OAEP.
            fragmento[0] = 1;
            System.arraycopy(datos, i, fragmento, 1, longitud);
            BigInteger mensaje = new BigInteger(1, fragmento);
            BigInteger cifrado = cifrar(mensaje, llavePublica);
            byte[] bytes = cifrado.toByteArray();
            // BigInteger puede agregar un cero de signo. No forma parte del bloque.
            int inicio = bytes.length > tamCifrado ? 1 : 0;
            int cantidad = bytes.length - inicio;
            // Cada bloque cifrado ocupa exactamente tamCifrado bytes.
            System.arraycopy(bytes, inicio, resultado, salida + tamCifrado - cantidad, cantidad);
            i += longitud;
            salida += tamCifrado;
        }
        return resultado;
    }

    @Override
    public byte[] descifrar(byte[] datos) {
        validarDatos(datos);
        if (llavePrivada == null) throw new IllegalArgumentException("Se requiere la llave privada RSA");
        int tamOriginal = tamanoFragmento(llavePrivada[1]);
        int tamCifrado = tamanoCifrado(llavePrivada[1]);
        if (datos.length % tamCifrado != 0) {
            throw new IllegalArgumentException("Longitud de datos cifrados RSA incorrecta");
        }
        ByteArrayOutputStream resultado = new ByteArrayOutputStream(datos.length);
        for (int i = 0; i < datos.length; i += tamCifrado) {
            BigInteger cifrado = new BigInteger(1, datos, i, tamCifrado);
            byte[] fragmento = descifrar(cifrado, llavePrivada).toByteArray();
            int longitud = fragmento.length - 1;
            // Todos los fragmentos salvo el último deben estar completos.
            if (fragmento[0] != 1 || longitud <= 0 || longitud > tamOriginal
                    || (i < datos.length - tamCifrado && longitud != tamOriginal)) {
                throw new IllegalArgumentException("Fragmento RSA inválido. Revise la llave o los datos");
            }
            resultado.write(fragmento, 1, longitud);
        }
        return resultado.toByteArray();
    }

    private static int tamanoFragmento(BigInteger n) {
        // Con el marcador 01, el entero tiene como máximo 8*tamano + 1 bits.
        // Reservamos un bit adicional para garantizar que el entero sea menor que n.
        int tamano = (n.bitLength() - 2) / 8;
        if (tamano < 1) throw new IllegalArgumentException("El módulo RSA es demasiado pequeño para cifrar bytes");
        return tamano;
    }

    private static int tamanoCifrado(BigInteger n) {
        return (n.bitLength() - 1) / 8 + 1;
    }

    private static void validarDatos(byte[] datos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("Los datos RSA no pueden ser nulos o vacíos");
        }
    }

    private static void validarLlave(BigInteger[] llave) {
        if (llave == null || llave.length != 2 || llave[0] == null || llave[1] == null
                || llave[1].compareTo(BigInteger.valueOf(3)) <= 0 || !llave[1].testBit(0)
                || llave[0].compareTo(BigInteger.ONE) <= 0 || llave[0].compareTo(llave[1]) >= 0) {
            throw new IllegalArgumentException("Llave RSA inválida: se requiere exponente y módulo positivos");
        }
    }
}
