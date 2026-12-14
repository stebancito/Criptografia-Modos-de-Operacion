# Cifrado de imágenes en Java

## Materia
Introduction to Cryptography

## Integrantes

- Rios Gomez Juan Esteban
- Huichin Rosas Rodolfo Jessait

## Propósito del proyecto

Desarrollar una aplicación de escritorio en Java 21 con Swing para cifrar y descifrar imágenes mediante los algoritmos Hill, DES, AES y RSA. Se implementan los modos de operación ECB, CBC y CFB para los cifradores por bloques, así como la generación y validación de llaves.

El proyecto permite cifrar los archivos completos, visualizar el efecto del cifrado sobre los componentes RGB y verificar la recuperación de la imagen original mediante SHA-256.

## Estructura del proyecto

| Directorio | Contenido |
|---|---|
| `src/algoritmoscifradores/` | Algoritmos de cifrado y manejo de llaves. |
| `src/modosoperacion/` | ECB, CBC, CFB, padding PKCS#7, XOR y vector de inicialización. |
| `src/manejoimagenes/` | Carga de imágenes, extracción RGB y reconstrucción. |
| `src/manejoarchivos/` | Lectura, escritura y almacenamiento de archivos cifrados. |
| `src/procesamiento/` | Motor criptográfico y función hash SHA-256. |
| `src/interfazgrafica/` | Interfaz gráfica desarrollada con Swing. |
| `src/test/` | Pruebas de funcionamiento e integración. |
| `imagenes_prueba/` | Imágenes utilizadas para las pruebas. |
| `pruebasManejoImagenes/` | Pruebas de procesamiento de imágenes. |
| `out/` | Archivos compilados de Java. |


## Compilación y ejecución

Se requiere Java 21 o superior. Ejecutar los siguientes comandos desde la raíz del proyecto en Linux o WSL.

### Compilar

```bash
mkdir -p out
javac -encoding UTF-8 --release 21 -d out $(find src -name "*.java")
```

### Ejecutar

```bash
java -cp out interfazgrafica.Main
```

## Intrucciones del proyecto 
- Objetivo
Desarrollar una aplicación de escritorio en el lenguaje de programación Java que permita realizar el cifrado y descifrado de imágenes mediante algoritmos de criptografía clásica, simétrica y asimétrica, incorporando diferentes modos de operación y mecanismos de generación de llaves.

Actividades a realizar
- Implementar los algoritmos criptográficos Hill, DES, AES y RSA.
- Comprender y aplicar diferentes modos de operación de los cifradores de bloque.
- Implementar los mecanismos de generación y validación de llaves criptográficas.
- Desarrollar una interfaz gráfica que permita parametrizar las operaciones criptográficas.
- Visualizar las diferencias entre una imagen original y una imagen descifrada.
- Garantizar la recuperación de la imagen original mediante el proceso de descifrado.
- Analizar las características, ventajas, limitaciones y propiedades de seguridad de los algoritmos implementados.
- Demostrar el dominio de los fundamentos matemáticos y criptográficos estudiados durante el semestre.

Requerimientos
- Seleccionar imágenes desde el sistema de archivos.
- Leer imágenes en formatos BMP, PNG, JPG y JPEG.
- Visualizar la imagen original.
- Obtener las dimensiones de la imagen.
- Obtener el tamaño del archivo en bytes.
- Obtener los componentes RGB de cada píxel.
- Convertir la información de la imagen en una secuencia de bytes.
- Exportar los datos cifrados.
- Guardar la imagen recuperada después del descifrado.
- La herramienta deberá permitir seleccionar cualquiera de los siguientes algoritmos: Hill, DES, AES y RSA.
- Para los algoritmos simétricos y Hill se deberán implementar los siguientes modos de operación: ECB, CBC y CFB.
- La aplicación deberá contar con una interfaz gráfica desarrollada mediante Java Swing o JavaFX o en caso de hacer una - aplicación Web, el SW deberá estar en Java mientras que la interfaz deberá estar en React o Angular.
- Los módulos mínimos deberán ser: carga de archivos, configuración (selección de algoritmos y modos de operación), generación de llaves, cifrado y descifrado.
- El proyecto deberá desarrollarse obligatoriamente en Java 21 o superior.
- La validación de resultados se realizará mediante la aplicación de una función hash(SHA256) sobre la imagen original y la imagen recuperada.

Entregables
- Código fuente.
- Rúbrica de evaluación
- Interfaz gráfica 20%
- Motor de procesamiento 20%
- Evaluación individual teórica 60%