# Cifrado de imágenes en Java

Proyecto académico para estudiar la manipulación de imágenes en Java y, posteriormente, implementar su **cifrado y descifrado mediante algoritmos de cifrado por bloques y diferentes modos de operación**.

> **Estado actual:** fase de aprendizaje y manejo de imágenes. El programa `Imagenes` compartido hasta ahora **lee una imagen, consulta sus píxeles, la convierte a escala de grises, guarda el resultado y extrae sus canales RGB en un arreglo de bytes**. **Todavía no realiza operaciones de cifrado ni descifrado.**

## 1. Objetivo del proyecto

El objetivo general es desarrollar un programa que permita seleccionar:

- Un **algoritmo de cifrado/descifrado**: Hill, AES o DES.
- Un **modo de operación**: ECB (*Electronic Codebook*), CBC (*Cipher Block Chaining*) o CFB (*Cipher Feedback*).

La finalidad es aplicar las combinaciones que resulten compatibles para cifrar y descifrar datos de imágenes. Parte del trabajo pendiente consiste en investigar y definir el **vector de inicialización (IV)** y su tratamiento en los modos que lo requieren.

**Importante:** los algoritmos y modos anteriores son los previstos para el proyecto; no son funciones implementadas en el código actual. Hill necesitará una implementación y una adaptación de bloques definidas para el proyecto. DES se contempla con fines educativos: no es adecuado para proteger información real por su seguridad insuficiente. ECB tampoco debe considerarse un modo seguro para proteger imágenes reales, ya que puede revelar patrones.

## 2. Requisitos para la práctica actual

- Tener instalado un **JDK** con `javac` y `java` disponibles en la terminal.
- Contar con una imagen de entrada llamada `bird.jpg`, ubicada en el mismo directorio desde el que se ejecuta el programa (o ajustar su ruta en el código).
- No se necesitan dependencias externas para la manipulación básica: se utilizan clases incluidas en Java.

### Archivos de la práctica

```text
proyecto/
├── Imagenes.java      # Programa de prueba de manejo de imágenes
├── bird.jpg           # Imagen de entrada (aportada por quien ejecute el programa)
├── README.md          # Documentación
└── resultado.jpg      # Archivo generado al ejecutar el programa
```

El esquema describe los archivos necesarios y el resultado esperado; **no implica que todos estén ya incorporados al repositorio**.

## 3. Compilación y ejecución

Desde la terminal, dentro de la carpeta que contiene `Imagenes.java`:

```bash
javac Imagenes.java
java Imagenes
```

El programa actual:

1. Abre `bird.jpg`.
2. Muestra en consola el ancho y el alto de la imagen.
3. Obtiene el valor ARGB del píxel `(0, 0)` y lo imprime como entero decimal.
4. Recorre los píxeles y convierte la imagen a escala de grises.
5. Guarda la imagen modificada como `resultado.jpg`.
6. Extrae los canales **RGB de la imagen ya modificada** en un `byte[]` y muestra su contenido en consola.

**Nota:** el método `arregloBytes()` se llama *después* de modificar la imagen. Por tanto, el arreglo contiene los valores RGB de la versión en escala de grises, no los de la imagen original. La salida en consola puede ser muy extensa si la imagen tiene muchos píxeles.

## 4. ¿Cómo se manejan las imágenes en Java?

### 4.1. `BufferedImage` e `ImageIO`

Las clases utilizadas son:

```java
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
```

- **`BufferedImage`** representa una imagen en memoria y permite leer o modificar sus píxeles.
- **`ImageIO`** permite leer y escribir imágenes utilizando los formatos compatibles con el entorno de Java.
- **`File`** representa la ruta al archivo que se desea leer o crear.
- **`IOException`** permite manejar errores relacionados con operaciones de entrada y salida.

La lectura se realiza con:

```java
BufferedImage imagen = ImageIO.read(new File("bird.jpg"));
```

Para conocer las dimensiones:

```java
int ancho = imagen.getWidth();
int alto = imagen.getHeight();
```

Una imagen de `ancho × alto` contiene `ancho * alto` posiciones de píxel. En `getRGB(x, y)`, **`x` es la columna** y **`y` es la fila**; la esquina superior izquierda corresponde a `(0, 0)`.

### 4.2. Píxeles y canales de color

Un píxel RGB está formado por tres canales de color, normalmente representados con 8 bits cada uno:

| Canal | Significado | Intervalo |
| --- | --- | --- |
| R | Rojo (*red*) | 0–255 |
| G | Verde (*green*) | 0–255 |
| B | Azul (*blue*) | 0–255 |

En el modelo **ARGB** se añade un cuarto canal, **A (Alpha)**, para indicar transparencia u opacidad. Así, un píxel ARGB dispone de cuatro componentes de 8 bits, que suman **32 bits**.

El método:

```java
int pixel = imagen.getRGB(x, y);
```

devuelve los cuatro componentes empaquetados en un `int` de la forma:

```text
    A        R        G        B
[8 bits] [8 bits] [8 bits] [8 bits]
```

El valor decimal de `pixel` puede ser negativo porque `int` es un tipo con signo; eso **no** significa que los canales de color sean negativos.

### 4.3. Extraer los canales mediante desplazamientos y máscaras

En el código se emplean las siguientes operaciones:

```java
int alpha = (pixel >> 24) & 0xFF;
int red   = (pixel >> 16) & 0xFF;
int green = (pixel >> 8)  & 0xFF;
int blue  = pixel & 0xFF;
```

- **`>> n`** desplaza los bits hacia la derecha `n` posiciones para llevar el canal deseado a los 8 bits menos significativos.
- **`&`** es el operador AND a nivel de bits.
- **`0xFF`** es el número hexadecimal `FF`, equivalente a `255` en decimal y `11111111` en binario.
- **`& 0xFF`** conserva únicamente los 8 bits menos significativos, eliminando los demás.

Por ejemplo, si un píxel tiene el valor hexadecimal `0xFF3366CC`, sus canales son `A=255`, `R=51`, `G=102` y `B=204`.

En este contexto, `>>` es válido porque la máscara elimina los bits superiores; también puede usarse `>>>` (desplazamiento a la derecha sin propagación del signo).

### 4.4. Recorrer una imagen y modificar sus píxeles

El programa original recorre cada posición con dos ciclos:

```java
for (int i = 0; i < ancho; i++) {
    for (int j = 0; j < alto; j++) {
        int pixel = imagen.getRGB(i, j);
        // Procesamiento del píxel...
    }
}
```

Este orden es **por columnas**: se mantiene fija una columna y se recorren sus filas antes de pasar a la siguiente. Es válido, aunque es más frecuente recorrer primero las filas:

```java
for (int y = 0; y < alto; y++) {
    for (int x = 0; x < ancho; x++) {
        int pixel = imagen.getRGB(x, y);
    }
}
```

Para reconstruir correctamente una imagen a partir de los datos extraídos, **el orden de recorrido debe ser el mismo al extraer y al reconstruir**.

En la práctica, la escala de grises se calcula mediante el promedio de los tres canales:

```java
int gris = (r + g + b) / 3;
```

Luego se construye un nuevo píxel con los tres canales iguales y Alpha opaco:

```java
int nuevoPixel = (255 << 24)
               | (gris << 16)
               | (gris << 8)
               | gris;

imagen.setRGB(i, j, nuevoPixel);
```

Aquí, **`<<`** desplaza los valores a la posición de su canal y **`|`** combina los bits para formar el nuevo píxel. Finalmente, `setRGB(x, y, valor)` **modifica el píxel de la imagen en memoria**.

El resultado se guarda en un archivo mediante:

```java
ImageIO.write(imagen, "jpg", new File("resultado.jpg"));
```

> **Precisión:** el promedio `(r + g + b) / 3` es una transformación sencilla a grises, no una conversión basada en luminancia perceptual. Además, JPEG utiliza compresión con pérdida: si más adelante se requiere recuperar exactamente cada byte de una imagen procesada, convendrá usar una representación sin pérdida, como PNG, o conservar directamente los datos binarios.

## 5. Convertir la imagen a un arreglo de bytes

El método de la práctica es:

```java
public static byte[] arregloBytes(BufferedImage imagen) {
    int ancho = imagen.getWidth();
    int alto = imagen.getHeight();

    byte[] datos = new byte[ancho * alto * 3];
    int idx = 0;

    for (int i = 0; i < ancho; i++) {
        for (int j = 0; j < alto; j++) {
            int pixel = imagen.getRGB(i, j);

            int r = (pixel >> 16) & 0xFF;
            int g = (pixel >> 8) & 0xFF;
            int b = pixel & 0xFF;

            datos[idx++] = (byte) r;
            datos[idx++] = (byte) g;
            datos[idx++] = (byte) b;
        }
    }

    return datos;
}
```

### 5.1. ¿Por qué `ancho * alto * 3`?

Se reserva espacio para **tres bytes por píxel** (R, G y B). Por ejemplo, una imagen de `100 × 50` necesita `100 * 50 * 3 = 15 000` bytes de datos RGB sin comprimir.

El resultado queda organizado como:

```text
[R1, G1, B1, R2, G2, B2, R3, G3, B3, ...]
```

`idx++` utiliza el índice actual y luego lo incrementa, de modo que los componentes se guardan en posiciones consecutivas.

El método **no guarda Alpha**. Por tanto, si la imagen tiene transparencia, esta información no estará presente en el arreglo resultante.

### 5.2. ¿Por qué convertir a `byte` y luego utilizar `& 0xFF`?

En Java, `byte` es un entero de **8 bits con signo**, con valores de `-128` a `127`. Un canal RGB, en cambio, se interpreta entre `0` y `255`.

```java
byte dato = (byte) 200;
System.out.println(dato);        // -56
System.out.println(dato & 0xFF); // 200
```

La conversión conserva los ocho bits. Al aplicar `& 0xFF` cuando se lee el byte, recuperamos su interpretación como valor sin signo.

Por ello, si se desea **imprimir los canales como números de 0 a 255**, es preferible:

```java
for (byte b : datos) {
    System.out.printf("%d ", b & 0xFF);
}
```

### 5.3. ¿Por qué no guardar cada píxel como un `int`?

También es posible almacenar los píxeles completos en un arreglo de enteros:

```java
int[] pixeles = imagen.getRGB(
    0, 0, ancho, alto, null, 0, ancho
);
```

Este arreglo contiene **un valor ARGB por posición**. Es útil para manipular píxeles enteros, pero las API habituales de cifrado, como `Cipher.doFinal(...)` de Java, reciben arreglos de bytes (`byte[]`). Por eso conviene extraer los canales o convertir los enteros a bytes antes del cifrado.

No debe confundirse **el arreglo de bytes RGB de los píxeles** con **los bytes del archivo `.jpg` o `.png`**: los archivos tienen su propia codificación y pueden usar compresión.

## 6. Relación con el cifrado de imágenes

El flujo previsto de procesamiento es:

```text
Imagen de entrada
       |
       v
Lectura con ImageIO y BufferedImage
       |
       v
Extracción de canales RGB -> byte[]
       |
       v
Cifrado de bloques (algoritmo + modo de operación)
       |
       v
Datos cifrados + información necesaria para descifrar
       |
       v
Descifrado y recuperación de los bytes originales
       |
       v
Reconstrucción de la imagen
```

Los algoritmos de cifrado no necesitan comprender los colores: reciben datos binarios. La reconstrucción consiste en reagrupar los bytes en canales, conservar las dimensiones de la imagen y respetar el orden en que se extrajeron.

Para la implementación futura habrá que definir, entre otras cuestiones:

- El formato utilizado para conservar **dimensiones, bytes cifrados y metadatos necesarios**.
- El tratamiento del **relleno (*padding*)**, cuando corresponda.
- Cómo generar y conservar el **IV** en CBC y CFB (ECB no utiliza IV).
- Las condiciones para combinar cada algoritmo con cada modo.
- Cómo conservar los bytes sin pérdidas durante el cifrado y descifrado.

**Advertencia:** un texto cifrado puede tener una longitud distinta del arreglo RGB de entrada (por ejemplo, por el relleno de bloques). No siempre será posible convertirlo directamente en una imagen RGB con las dimensiones originales. Para garantizar el descifrado, deben conservarse los datos cifrados íntegros, no únicamente una representación visual de ellos.

## 7. Próximos pasos

Estos son objetivos **pendientes**, no características ya disponibles:

1. Extraer los canales RGB de la imagen original antes de cualquier transformación visual.
2. Reconstruir una imagen desde `byte[]` y verificar que sus valores RGB coincidan con los iniciales.
3. Separar y procesar los datos en bloques de longitud definida.
4. Implementar y probar los algoritmos Hill, AES y DES conforme al alcance académico.
5. Incorporar los modos de operación ECB, CBC y CFB, incluidas las reglas sobre IV y relleno.
6. Implementar el descifrado, la selección de algoritmo y modo, y las verificaciones de recuperación correcta.

## 8. Consideraciones de la práctica

- `ImageIO.read(...)` puede fallar o devolver `null` si el formato no es reconocido; antes de procesar se debería validar el resultado.
- Si la imagen es grande, imprimir **todos** los bytes puede producir demasiada salida. Para depurar, conviene mostrar solo una muestra o estadísticas.
- Para probar recuperaciones exactas, evita usar JPEG como formato intermedio; prefiere PNG o datos binarios sin pérdida.
- El método actual convierte la misma instancia `BufferedImage` a escala de grises. Si se desea preservar la versión original en memoria, hay que extraer los datos **antes** de modificarla o crear una copia.
- El orden de los píxeles, la cantidad de canales y sus dimensiones deben quedar definidos para reconstruir correctamente los datos.

---

**Alcance de este README:** documentación del planteamiento del proyecto y de la primera práctica `Imagenes` en Java. Se actualizará conforme se incorporen las funcionalidades de cifrado y descifrado.
