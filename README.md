# Cifrado de imágenes en Java

Proyecto académico de criptografía para implementar y comparar los modos de operación ECB (Electronic Codebook), CBC (Cipher Block Chaining) y CFB (Cipher Feedback) utilizando los algoritmos Hill, AES y DES. El usuario podrá seleccionar un algoritmo y un modo, cifrar una imagen, visualizar el resultado y recuperar sus componentes RGB originales mediante el descifrado.

## Objetivos

- Implementar manualmente los tres modos de operación, sin delegar su lógica a bibliotecas criptográficas.
- Implementar Hill con aritmética módulo 256 y utilizar `javax.crypto.Cipher` para las operaciones de bloque de AES y DES.
- Investigar la generación, tamaño, uso y almacenamiento del vector de inicialización (IV).
- Comparar visualmente las nueve combinaciones de algoritmo y modo, y verificar la recuperación exacta de los datos RGB.


## Requisitos

- JDK (se recomienda Java 17 o superior).
- Git para control de versiones.
- Bibliotecas estándar de Java (`java.awt.image`, `javax.imageio`, `javax.crypto`, `java.security`). No se requieren frameworks ni dependencias externas para la base.

## Estructura inicial

```text
CifradoImagenes/
├── src/
│   ├── algoritmos/
│   │   └── AlgoritmoCifrado.java
│   ├── modos/
│   │   └── ModoOperacion.java
│   └── imagenes/
│       └── Imagenes.java
├── README.md
└── .gitignore
```

`Imagenes.java` corresponde al ejercicio previo; al moverlo a `src/imagenes/` debe agregarse `package imagenes;` antes de los imports. Las clases Hill, AES, DES, ECB, CBC y CFB se añadirán conforme se implementen. No se crean clases abstractas ni paquetes adicionales hasta que exista una necesidad concreta.

## Contratos de trabajo

### Algoritmos de cifrado

Archivo `src/algoritmos/AlgoritmoCifrado.java`:

```java
package algoritmos;

public interface AlgoritmoCifrado {
    int obtenerTamanoBloque();
    byte[] cifrarBloque(byte[] bloque);
    byte[] descifrarBloque(byte[] bloque);
}
```

Cada implementación mantiene su clave internamente, recibida por constructor. Las funciones de cifrado y descifrado reciben exactamente un bloque y retornan un arreglo nuevo del mismo tamaño, sin modificar el original. Los bloques nulos o de longitud incorrecta se rechazan con `IllegalArgumentException`. El algoritmo no maneja padding ni IV. Su tamaño de bloque debe permanecer fijo para esa instancia.

| Algoritmo | Tamaño del bloque | Representación propuesta de la clave |
| --- | --- | --- |
| Hill | n bytes | Matriz n × n invertible módulo 256 |
| AES | 16 bytes | 16, 24 o 32 bytes |
| DES | 8 bytes | 8 bytes (56 bits efectivos) |

Para Hill se interpretan los bytes como valores de 0 a 255 mediante `& 0xFF`. El determinante de la matriz debe ser coprimo con 256 (impar). Para compatibilidad con PKCS#7, se admiten tamaños de bloque de 1 a 255 bytes.

Para AES y DES se utilizarán las transformaciones `AES/ECB/NoPadding` y `DES/ECB/NoPadding`, exclusivamente para procesar bloques individuales. Las excepciones criptográficas de Java podrán envolverse en `IllegalArgumentException` para parámetros inválidos o `IllegalStateException` para errores internos, sin modificar el contrato. Las transformaciones CBC y CFB de Java podrán utilizarse como referencia en pruebas, no en la implementación de los modos.

### Modos de operación

Archivo `src/modos/ModoOperacion.java`:

```java
package modos;

import algoritmos.AlgoritmoCifrado;

public interface ModoOperacion {
    byte[] cifrar(byte[] datos, AlgoritmoCifrado algoritmo, byte[] iv);
    byte[] descifrar(byte[] datos, AlgoritmoCifrado algoritmo, byte[] iv);
}
```

Los modos operan sobre el arreglo completo de bytes. Obtienen el tamaño de bloque mediante `algoritmo.obtenerTamanoBloque()` y utilizan exclusivamente los métodos de la interfaz. No modifican los datos ni el IV recibidos y retornan un arreglo nuevo. Los parámetros inválidos (datos o algoritmo nulos, IV inválido, longitud cifrada inválida o padding incorrecto) se rechazan con `IllegalArgumentException`.

| Modo | IV | Padding | Descifrado |
| --- | --- | --- | --- |
| ECB | `null` | PKCS#7 | `descifrarBloque` |
| CBC | Un bloque | PKCS#7 | `descifrarBloque` y XOR |
| CFB | Un bloque | Ninguno | `cifrarBloque` y XOR |

ECB y CBC agregan padding PKCS#7 incluso si los datos ya son múltiplos del bloque. El descifrado valida y retira el padding. CFB utilizará realimentación de bloque completo, truncando la salida del cifrador cuando el último segmento sea parcial. El resultado CFB tiene la misma longitud que los datos originales. Los modos aceptan datos originales de longitud arbitraria, incluso cero.

### Vector de inicialización

CBC y CFB requieren un IV impredecible y nuevo por cada cifrado, generado con `SecureRandom.nextBytes()`. Su longitud es igual al tamaño de bloque. El IV no es una clave ni necesita ser secreto, pero debe conservarse exactamente para descifrar. ECB no usa IV. Su implementación se realizará en una fase posterior.

## Manejo de imágenes en Java

### Lectura de una imagen

`BufferedImage` representa una imagen en memoria y permite consultar sus dimensiones y valores de píxel. `ImageIO` permite leer y escribir imágenes.

```java
BufferedImage imagen = ImageIO.read(new File("bird.jpg"));
if (imagen == null) {
    throw new IOException("Formato de imagen no reconocido");
}
int ancho = imagen.getWidth();
int alto = imagen.getHeight();
```

Imports necesarios para los ejemplos: `java.awt.image.BufferedImage`, `java.io.File`, `java.io.IOException` y `javax.imageio.ImageIO`.

### Representación RGB y ARGB

`getRGB(x, y)` devuelve un entero de 32 bits organizado como ARGB: 8 bits de alfa, 8 de rojo, 8 de verde y 8 de azul. Para el proyecto se utilizarán solo los canales RGB.

```java
int pixel = imagen.getRGB(x, y);
int rojo = (pixel >> 16) & 0xFF;
int verde = (pixel >> 8) & 0xFF;
int azul = pixel & 0xFF;
```

El operador `>>` desplaza los bits y la máscara `& 0xFF` conserva únicamente los ocho bits de interés. Un `byte` de Java tiene signo (−128 a 127), pero conserva los ocho bits originales de un componente RGB; al interpretarlo como entero de 0 a 255 se usa `byte & 0xFF`.

### Conversión de la imagen a bytes

La representación utilizada es `[R, G, B, R, G, B, ...]`, con `ancho * alto * 3` bytes. Se recomienda recorrer las filas de arriba abajo y cada fila de izquierda a derecha. El siguiente ejemplo describe la lógica de `arregloBytes`; debe mantenerse el mismo orden al reconstruir la imagen.

```java
public static byte[] arregloBytes(BufferedImage imagen) {
    int ancho = imagen.getWidth();
    int alto = imagen.getHeight();
    byte[] datos = new byte[ancho * alto * 3];
    int indice = 0;

    for (int y = 0; y < alto; y++) {
        for (int x = 0; x < ancho; x++) {
            int pixel = imagen.getRGB(x, y);
            datos[indice++] = (byte) ((pixel >> 16) & 0xFF);
            datos[indice++] = (byte) ((pixel >> 8) & 0xFF);
            datos[indice++] = (byte) (pixel & 0xFF);
        }
    }
    return datos;
}
```

También es posible representar cada píxel como un `int` ARGB, pero AES y DES trabajan con bytes y los bloques pueden atravesar límites de píxel. El arreglo de bytes evita conversiones adicionales al ejecutar los modos de operación.

### Reconstrucción de una imagen

La reconstrucción realizará el proceso inverso. A partir de las dimensiones originales y los bytes RGB se construirá un `BufferedImage` de tipo `TYPE_INT_RGB`.

```java
// Fragmento ilustrativo para un píxel, no implementación completa.
int rojo = datos[indice++] & 0xFF;
int verde = datos[indice++] & 0xFF;
int azul = datos[indice++] & 0xFF;
int pixel = (rojo << 16) | (verde << 8) | azul;
imagen.setRGB(x, y, pixel);
```

Los desplazamientos colocan los componentes en su posición y el operador OR (`|`) los combina en un entero. La imagen reconstruida se guardará preferentemente en PNG para no alterar los valores RGB mediante compresión con pérdida. Las pruebas previas de escala de grises y manipulación de píxeles son ejercicios independientes: no se convertirán las imágenes a gris antes de cifrarlas.

La recuperación exacta se refiere a los componentes RGB obtenidos después de leer la imagen, no a los bytes originales del archivo JPEG/PNG, metadatos o transparencia.

### Visualización y almacenamiento (pendiente)

ECB y CBC pueden generar más bytes que la cantidad de componentes RGB debido al padding. La imagen PNG cifrada servirá únicamente para visualizar los primeros `ancho * alto * 3` bytes. Los datos cifrados completos, dimensiones, algoritmo, modo e IV se conservarán en un archivo separado; el formato exacto se definirá durante la integración. La clave no se guardará en ese archivo. No se descartará ningún byte necesario para descifrar.

## Compilación de la base

Desde la raíz del repositorio, en Linux, macOS o PowerShell:

```sh
javac -encoding UTF-8 -d out src/algoritmos/AlgoritmoCifrado.java src/modos/ModoOperacion.java
```

Las interfaces no tienen método `main`, por lo que todavía no se ejecutan directamente. Si se conserva el ejercicio `Imagenes.java` con su método `main`, después de agregar su declaración de paquete puede compilarse y ejecutarse por separado:

```sh
javac -encoding UTF-8 -d out src/imagenes/Imagenes.java
java -cp out imagenes.Imagenes
```

La prueba anterior utilizaba `bird.jpg` y generaba `resultado.jpg`; la ubicación efectiva de los archivos depende de las rutas que use el código existente y del directorio de ejecución. Cuando exista la clase principal del proyecto se documentará el comando de ejecución definitivo.

## Distribución del trabajo

| Fase | Integrante 1 (modos e imágenes) | Integrante 2 (algoritmos) |
| --- | --- | --- |
| 0 | Acordar interfaces y estructura | Adaptar Hill al contrato |
| 1 | XOR, padding y ECB; cifrador de prueba | Hill y pruebas de bloques |
| 2 | CBC y generación de IV | AES |
| 3 | CFB y pruebas | DES |
| 4 | Reconstrucción y almacenamiento | Manejo de claves y menú |
| 5 | Integrar y validar las nueve combinaciones | Integrar y validar las nueve combinaciones |

Cada integrante podrá trabajar independientemente: los algoritmos se prueban con bloques individuales y los modos con una implementación temporal reversible de `AlgoritmoCifrado` destinada exclusivamente a pruebas. Se añadirán métodos auxiliares y clases de prueba cuando se necesiten, no por adelantado.

## Flujo de trabajo con Git

Se mantendrá `main` como rama estable. Cada funcionalidad tendrá una rama breve, por ejemplo `feature/hill`, `feature/aes`, `feature/ecb` o `feature/cbc`.

```sh
git switch main
git pull origin main
git switch -c feature/ecb
# Desarrollar y probar la funcionalidad.
git add src/modos/
git commit -m "feat: implementar modo ECB"
git push -u origin feature/ecb
```

Crear un pull request a `main` cuando la funcionalidad compile y sus pruebas sean satisfactorias. Evitar cambiar las interfaces compartidas sin acuerdo de ambos integrantes. No subir archivos `.class`, salidas generadas ni claves reales. Un `.gitignore` básico puede incluir `out/`, `*.class` y `salida/`.

## Validación prevista

- [ ] Probar Hill, AES y DES con bloques de tamaño válido e inválido.
- [ ] Implementar y probar ECB, CBC y CFB de forma independiente.
- [ ] Verificar casos de longitud cero, múltiplos exactos y últimos bloques parciales.
- [ ] Contrastar los resultados con casos esperados conocidos y, cuando corresponda, las transformaciones de referencia de Java.
- [ ] Cifrar y descifrar una imagen con cada una de las nueve combinaciones.
- [ ] Comparar los bytes originales y recuperados mediante `Arrays.equals`.
- [ ] Comparar visualmente los patrones de las imágenes cifradas y el efecto de cambiar el IV.

## Alcance de seguridad

El proyecto es educativo. Hill y DES no son adecuados para proteger información moderna, ECB revela patrones y los modos CBC/CFB no proporcionan autenticación por sí solos. No utilizar este proyecto para proteger información sensible en producción.
