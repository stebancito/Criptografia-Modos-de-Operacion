package interfazgrafica;

import algoritmoscifradores.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.util.HexFormat;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import manejoarchivos.*;
import manejoimagenes.Imagenes;
import procesamiento.Hash;
import procesamiento.MotorCriptografico;


// Ventana de Swing
public class VentanaPrincipal extends JFrame {

    // Componentes de la interfaz
    private final JComboBox<String> algoritmos = new JComboBox<>(new String[]{"HILL", "DES", "AES", "RSA"});
    private final JComboBox<String> modos = new JComboBox<>(new String[]{"ECB", "CBC", "CFB"});
    private final JComboBox<Integer> bitsAES = new JComboBox<>(new Integer[]{128, 192, 256});

    private final JTextArea llave = new JTextArea(3, 20);
    private final JLabel etiquetaLlave = new JLabel("Llave (hexadecimal o matriz Hill)");

    private final JLabel informacion = new JLabel("Sin imagen seleccionada");
    private final JLabel informacionEnc = new JLabel("Sin archivo cifrado");
    private final JLabel estado = new JLabel("Seleccione una imagen o un archivo cifrado.");
    private final JLabel validacionRGB = new JLabel("RGB: sin comprobar");
    private final JLabel tiempoCifrado = new JLabel("Cifrado archivo: -");
    private final JLabel tiempoDescifrado = new JLabel("Descifrado archivo: -");

    private final JTextArea hashes = new JTextArea(3, 60);

    private final JButton abrir = new JButton("Abrir imagen");
    private final JButton importar = new JButton("Abrir archivo .enc");
    private final JButton generar = new JButton("Generar llave");
    private final JButton cargarLlave = new JButton("Abrir llave");
    private final JButton guardarLlave = new JButton("Guardar llave");
    private final JButton cifrar = new JButton("Cifrar archivo");
    private final JButton demostrar = new JButton("Visualizar cifrado RGB");
    private final JButton descifrar = new JButton("Descifrar archivo");
    private final JButton exportar = new JButton("Exportar .enc");
    private final JButton guardar = new JButton("Guardar imagen recuperada");
    private final JButton guardarRGB = new JButton("Guardar cifrado RGB (PNG)");
    private final JButton limpiar = new JButton("Limpiar");
    private final JButton salir = new JButton("Salir");
    private final JButton consultar = new JButton("Consultar RGB");

    private final JProgressBar progreso = new JProgressBar();

    private final PanelImagen vistaOriginal = new PanelImagen("Original");
    private final PanelImagen vistaCifrada = new PanelImagen("Cifrado RGB");
    private final PanelImagen vistaRecuperada = new PanelImagen("Recuperada");

    // Variables de estado
    private File archivoOriginal;
    private BufferedImage imagenOriginal;
    private ArchivoCifrado archivoCifrado;
    private byte[] datosRecuperados;
    private BufferedImage imagenRGBCifrada;
    private String nombreVistaRGB;
    private boolean ocupado;

    public VentanaPrincipal() {
        super("Criptografía de imágenes");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { salirAplicacion(); }
        });
        setMinimumSize(new Dimension(1050, 740));
        setSize(1280, 820);
        setLocationRelativeTo(null);


        // Panel principal con resultados
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenido.add(crearResultados(), BorderLayout.CENTER);

        // Panel inferior con configuración, estado y botones de acción
        JPanel inferior = new JPanel(new BorderLayout(0, 8));
        inferior.add(crearConfiguracion(), BorderLayout.CENTER);
        
        // Panel inferior con estado y botones de acción
        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.add(estado, BorderLayout.CENTER);
        progreso.setPreferredSize(new Dimension(100, 12));
        progreso.setVisible(false);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controles.add(progreso);
        controles.add(limpiar);
        controles.add(salir);
        pie.add(controles, BorderLayout.EAST);
        inferior.add(pie, BorderLayout.SOUTH);
        contenido.add(inferior, BorderLayout.SOUTH);
        setContentPane(contenido);

        algoritmos.setSelectedItem("AES");
        modos.setSelectedItem("CBC");
        conectarEventos();
        actualizarConfiguracionAlgoritmo();
        actualizarBotones();
    }

    // Construye el panel de configuración en tres columnas
    private JPanel crearConfiguracion() {
        // Panel de configuración con tres columnas: archivos, parámetros y acciones
        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Configuración"));

        // Archivos e información de la imagen, controlando posicion individual de cada botón con GridBagLayout
        JPanel archivos = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        // Colummna del componente de archivos
        c.gridx = 0;

        // Ancho y relleno de los botones
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 6, 3, 6);
        // Fila del componente de archivos
        c.gridy = 0;
        archivos.add(abrir, c);
        c.gridy++;
        archivos.add(importar, c);
        c.gridy++;
        archivos.add(informacion, c);
        c.gridy++;
        archivos.add(consultar, c);
        c.gridy++;
        // Alto de la columna de archivos, para que los botones se mantengan arriba y no se estiren verticalmente
        c.weighty = 1;
        archivos.add(Box.createVerticalGlue(), c);
        panel.add(archivos);

        // Algoritmo, modo y llave.
        JPanel parametros = new JPanel(new BorderLayout(0, 5));
        JPanel selectores = new JPanel(new GridLayout(2, 3, 6, 3));
        selectores.add(new JLabel("Algoritmo"));
        selectores.add(new JLabel("Modo"));
        selectores.add(new JLabel("AES (bits)"));
        selectores.add(algoritmos);
        selectores.add(modos);
        selectores.add(bitsAES);
        parametros.add(selectores, BorderLayout.NORTH);

        // Panel de llave con scroll y botón de generar
        JPanel panelLlave = new JPanel(new BorderLayout(0, 3));
        panelLlave.add(etiquetaLlave, BorderLayout.NORTH);
        llave.setLineWrap(true);
        llave.setWrapStyleWord(false);
        llave.setFont(new Font(Font.MONOSPACED, Font.PLAIN, Math.max(14, informacion.getFont().getSize())));
        llave.setRows(3);
        llave.setColumns(12);
        llave.setToolTipText("Llave visible para la práctica. No compartir llaves secretas.");
        panelLlave.add(new JScrollPane(llave), BorderLayout.CENTER);
        JPanel botonesLlave = new JPanel(new GridLayout(1, 3, 4, 0));
        botonesLlave.add(generar);
        botonesLlave.add(cargarLlave);
        botonesLlave.add(guardarLlave);
        panelLlave.add(botonesLlave, BorderLayout.SOUTH);
        parametros.add(panelLlave, BorderLayout.CENTER);
        panel.add(parametros);

        // Pabel de acciones con botones de cifrar, descifrar, exportar y guardar
        JPanel acciones = new JPanel(new GridLayout(6, 1, 0, 4));
        acciones.add(cifrar);
        acciones.add(demostrar);
        acciones.add(descifrar);
        acciones.add(exportar);
        acciones.add(guardar);
        acciones.add(guardarRGB);
        JPanel operaciones = new JPanel(new BorderLayout(0, 4));
        operaciones.add(acciones, BorderLayout.CENTER);
        operaciones.add(new JLabel("RSA: uso académico, sin OAEP"), BorderLayout.SOUTH);
        panel.add(operaciones);
        return panel;
    }


    // Crear el panel de resultados
    private JPanel crearResultados() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        // Panel de imagenes en 3 columnas
        JPanel imagenes = new JPanel(new GridLayout(1, 3, 6, 0));
        imagenes.add(vistaOriginal);
        imagenes.add(vistaRecuperada);
        imagenes.add(vistaCifrada);
        panel.add(imagenes, BorderLayout.CENTER);

        // Panel de resultados
        JPanel resultados = new JPanel(new BorderLayout(6, 6));
        resultados.setBorder(BorderFactory.createTitledBorder("Validación SHA-256 del archivo"));
        hashes.setEditable(false);
        hashes.setFont(new Font(Font.MONOSPACED, Font.PLAIN,
                Math.max(16, informacion.getFont().getSize() + 2)));
        hashes.setLineWrap(true);
        hashes.setWrapStyleWord(false);
        hashes.setRows(4);
        hashes.setMargin(new Insets(5, 8, 5, 8));
        hashes.setText("Original: -\nRecuperado: -");

        JScrollPane scrollHashes = new JScrollPane(hashes);
        scrollHashes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        resultados.add(scrollHashes, BorderLayout.CENTER);

        JPanel detalles = new JPanel(new GridLayout(1, 2, 10, 0));
        detalles.add(informacionEnc);
        detalles.add(validacionRGB);

        JPanel tiempos = new JPanel(new GridLayout(1, 3, 10, 0));
        tiempos.add(tiempoCifrado);
        tiempos.add(tiempoDescifrado);

        JPanel resumen = new JPanel(new GridLayout(2, 1, 0, 4));
        resumen.add(detalles);
        resumen.add(tiempos);

        resultados.add(resumen, BorderLayout.NORTH);
        panel.add(resultados, BorderLayout.SOUTH);
        return panel;
    }

    private void conectarEventos() {
        // Conectar botones a sus acciones
        abrir.addActionListener(e -> abrirImagen());
        importar.addActionListener(e -> abrirCifrado());
        generar.addActionListener(e -> intentar(this::generarLlave));
        cargarLlave.addActionListener(e -> intentar(this::abrirLlave));
        guardarLlave.addActionListener(e -> intentar(this::exportarLlave));
        cifrar.addActionListener(e -> intentar(this::cifrarArchivo));
        demostrar.addActionListener(e -> intentar(this::demostrarRGB));
        descifrar.addActionListener(e -> intentar(this::descifrarArchivo));
        exportar.addActionListener(e -> exportarArchivo());
        guardar.addActionListener(e -> guardarImagen());
        consultar.addActionListener(e -> consultarRGB());
        guardarRGB.addActionListener(e -> guardarCifradoRGB());
        limpiar.addActionListener(e -> limpiarTodo());
        salir.addActionListener(e -> salirAplicacion());
        algoritmos.addActionListener(e -> {
            llave.setText("");
            actualizarConfiguracionAlgoritmo();
            actualizarBotones();
        });
        bitsAES.addActionListener(e -> {
            if ("AES".equals(algoritmoSeleccionado())) llave.setText("");
        });
    }

    private String algoritmoSeleccionado() {
        return (String) algoritmos.getSelectedItem();
    }

    private String modoSeleccionado() {
        return (String) modos.getSelectedItem();
    }

    private boolean esRSA() {
        return "RSA".equals(algoritmoSeleccionado());
    }

    private void actualizarConfiguracionAlgoritmo() {
        if (esRSA()) {
            modos.setModel(new DefaultComboBoxModel<>(new String[]{"NINGUNO"}));
            etiquetaLlave.setText("RSA (pública / privada en hexadecimal)");
            llave.setToolTipText("Una línea por llave: publica: e n o privada: d n. Valores hexadecimales.");
        } else {
            if (modos.getItemCount() == 1) {
                modos.setModel(new DefaultComboBoxModel<>(new String[]{"ECB", "CBC", "CFB"}));
                modos.setSelectedItem("CBC");
            }
            etiquetaLlave.setText("Llave (hexadecimal o matriz Hill)");
            llave.setToolTipText("Llave visible para la práctica. No compartir llaves secretas.");
        }
    }

    private void abrirImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (BMP, PNG, JPG, JPEG)",
                "bmp", "png", "jpg", "jpeg"));
        selector.setAcceptAllFileFilterUsed(false);

        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = selector.getSelectedFile();
        ejecutar("Cargando imagen...", () -> {
            BufferedImage imagen = Imagenes.cargarImagen(archivo.getPath());
            long tamano = Archivos.obtenerTamano(archivo.getPath());
            return new ImagenCargada(imagen, tamano);
        }, resultado -> {
            archivoOriginal = archivo;
            imagenOriginal = resultado.imagen();
            limpiarResultados();
            informacion.setText("<html>" + escapar(archivo.getName()) + "<br>" + imagenOriginal.getWidth()
                    + " x " + imagenOriginal.getHeight() + " px<br>" + resultado.tamano() + " bytes</html>");
            vistaOriginal.mostrar(imagenOriginal, "Original");
            estado.setText("Imagen cargada.");
        });
    }

    private record ImagenCargada(BufferedImage imagen, long tamano) { }

    private void abrirCifrado() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Archivo cifrado", "enc"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = selector.getSelectedFile();
        ejecutar("Leyendo archivo cifrado...", () -> GestorArchivoCifrado.cargar(archivo.getPath()), resultado -> {
            archivoOriginal = null;
            imagenOriginal = null;
            limpiarResultados();
            vistaOriginal.mostrar(null, "Original");
            informacion.setText("Sin imagen original cargada");
            algoritmos.setSelectedItem(resultado.getAlgoritmo());
            modos.setSelectedItem(resultado.getModoOperacion());
            llave.setText("");
            mostrarCifrado(resultado);
            estado.setText("Archivo cifrado cargado. Introduzca la llave original.");
        });
    }

    private void limpiarTodo() {
        if (ocupado) return;
        archivoOriginal = null;
        imagenOriginal = null;
        limpiarResultados();
        vistaOriginal.mostrar(null, "Original");
        informacion.setText("Sin imagen seleccionada");
        algoritmos.setSelectedItem("AES");
        modos.setSelectedItem("CBC");
        bitsAES.setSelectedItem(128);
        llave.setText("");
        estado.setText("Seleccione una imagen o un archivo cifrado.");
        actualizarBotones();
    }

    private void salirAplicacion() {
        if (ocupado) {
            estado.setText("Hay una operación en curso.");
            return;
        }
        dispose();
    }

    private void limpiarResultados() {
        archivoCifrado = null;
        datosRecuperados = null;
        imagenRGBCifrada = null;
        nombreVistaRGB = null;
        tiempoCifrado.setText("Cifrado archivo: -");
        tiempoDescifrado.setText("Descifrado archivo: -");
        vistaCifrada.mostrar(null, "Cifrado RGB");
        vistaRecuperada.mostrar(null, "Recuperada");
        informacionEnc.setText("Sin archivo cifrado");
        validacionRGB.setText("RGB: sin comprobar");
        hashes.setText("Original: -\nRecuperado: -");
    }

    private void generarLlave() {
        if (esRSA()) {
            // Generar primos puede tardar; se utiliza el mismo SwingWorker de la aplicación.
            ejecutar("Generando llaves RSA...", () -> RSA.generarParLlaves(1024), par -> {
                llave.setText(llaveRSATexto("publica", par.publica) + "\n" + llaveRSATexto("privada", par.privada));
                llave.setCaretPosition(0);
                estado.setText("Llaves RSA generadas. Conserve la privada por separado.");
            });
            return;
        }
        String texto = switch (algoritmoSeleccionado()) {
            case "AES" -> HexFormat.of().formatHex(GeneradorLlaves.generarLlaveAES((Integer) bitsAES.getSelectedItem()));
            case "DES" -> HexFormat.of().formatHex(GeneradorLlaves.generarLlaveDES());
            case "HILL" -> matrizATexto(GeneradorLlaves.generarLlaveHill());
            default -> throw new IllegalArgumentException("Algoritmo no disponible");
        };
        llave.setText(texto);
        estado.setText("Llave generada. Consérvela por separado si desea recuperar el archivo después.");
    }

    private String llaveRSATexto(String tipo, BigInteger[] valores) {
        return tipo + ": " + valores[0].toString(16) + " " + valores[1].toString(16);
    }

    // Cada línea contiene el exponente y el módulo. Se admite una sola llave o el par.
    private RSA crearRSA(boolean necesitaPublica, boolean necesitaPrivada) {
        BigInteger[] publica = null;
        BigInteger[] privada = null;
        for (String linea : llave.getText().strip().split("\\R")) {
            if (linea.isBlank()) continue;
            String[] partes = linea.trim().split("\\s+", 3);
            if (partes.length != 3) {
                throw new IllegalArgumentException("RSA: use publica: e n o privada: d n (hexadecimal)");
            }
            BigInteger[] valores = {new BigInteger(partes[1], 16), new BigInteger(partes[2], 16)};
            switch (partes[0].toLowerCase(Locale.ROOT)) {
                case "publica:" -> {
                    if (publica != null) throw new IllegalArgumentException("Llave pública duplicada");
                    publica = valores;
                }
                case "privada:" -> {
                    if (privada != null) throw new IllegalArgumentException("Llave privada duplicada");
                    privada = valores;
                }
                default -> throw new IllegalArgumentException("Identificador de llave RSA no válido");
            }
        }
        if (necesitaPublica && publica == null) throw new IllegalArgumentException("Introduzca la llave pública RSA");
        if (necesitaPrivada && privada == null) throw new IllegalArgumentException("Introduzca la llave privada RSA");
        return new RSA(publica, privada);
    }

    // Formato de texto sencillo para conservar y volver a cargar las llaves de la práctica.
    private void abrirLlave() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Archivo de llave", "key", "txt"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = selector.getSelectedFile();
        ejecutar("Leyendo llave...", () -> {
            if (Files.size(archivo.toPath()) > 65536) throw new IOException("Archivo de llave demasiado grande");
            return Files.readString(archivo.toPath());
        }, texto -> {
            llave.setText(texto);
            llave.setCaretPosition(0);
            estado.setText("Llave cargada. Verifique el algoritmo seleccionado.");
        });
    }

    private void exportarLlave() {
        String texto = llave.getText().strip();
        if (texto.isEmpty()) throw new IllegalArgumentException("No hay una llave para guardar");
        if (esRSA()) {
            crearRSA(false, false); // Validar antes de exportar.
            String publica = "";
            String privada = "";
            for (String linea : texto.split("\\R")) {
                String limpia = linea.strip();
                if (limpia.toLowerCase(Locale.ROOT).startsWith("publica:")) publica = limpia;
                if (limpia.toLowerCase(Locale.ROOT).startsWith("privada:")) privada = limpia;
            }
            if (!publica.isEmpty() && !privada.isEmpty()) {
                int opcion = JOptionPane.showOptionDialog(this, "¿Qué llave RSA desea guardar?",
                        "Exportar RSA", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                        null, new String[]{"Pública", "Privada", "Ambas"}, "Pública");
                if (opcion < 0) return;
                texto = switch (opcion) {
                    case 0 -> publica;
                    case 1 -> privada;
                    default -> publica + "\n" + privada;
                };
            }
        } else {
            crearAlgoritmo(); // Validar el formato y tamaño de la llave existente.
        }
        final String contenido = texto;
        if (JOptionPane.showConfirmDialog(this,
                "La llave se guardará en texto claro. No comparta llaves secretas o privadas. ¿Continuar?",
                "Guardar llave", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        File destino = elegirDestino(algoritmoSeleccionado().toLowerCase(Locale.ROOT) + ".key");
        if (destino == null) return;
        ejecutar("Guardando llave...", () -> {
            Files.writeString(destino.toPath(), contenido + System.lineSeparator());
            return destino;
        }, archivo -> estado.setText("Llave guardada: " + archivo.getName()));
    }

    private String matrizATexto(int[][] matriz) {
        StringBuilder texto = new StringBuilder();
        for (int[] fila : matriz) {
            texto.append(fila[0]).append(' ').append(fila[1]).append(' ').append(fila[2]).append('\n');
        }
        return texto.toString().trim();
    }

    private AlgoritmoCifradoBloques crearAlgoritmo() {
        String texto = llave.getText().trim();
        if (texto.isEmpty()) throw new IllegalArgumentException("Genere o introduzca una llave");
        if ("HILL".equals(algoritmoSeleccionado())) {
            String[] valores = texto.split("\\s+");
            if (valores.length != 9) throw new IllegalArgumentException("Hill requiere nueve enteros separados por espacios");
            int[][] matriz = new int[3][3];
            for (int i = 0; i < 9; i++) matriz[i / 3][i % 3] = Integer.parseInt(valores[i]);
            return new HILL(matriz);
        }
        byte[] bytes = HexFormat.of().parseHex(texto.replaceAll("\\s+", ""));
        return "AES".equals(algoritmoSeleccionado()) ? new AES(bytes) : new DES(bytes);
    }

    private void cifrarArchivo() {
        String ruta = archivoOriginal.getPath();
        Callable<ArchivoCifrado> tarea;
        if (esRSA()) {
            RSA algoritmo = crearRSA(true, false);
            tarea = () -> MotorCriptografico.cifrarArchivo(ruta, algoritmo);
        } else {
            AlgoritmoCifradoBloques algoritmo = crearAlgoritmo();
            String modo = modoSeleccionado();
            tarea = () -> MotorCriptografico.cifrarArchivo(ruta, algoritmo, modo);
        }
        ejecutar("Cifrando archivo...", () -> medir(tarea), resultado -> {
            mostrarCifrado(resultado.datos());
            tiempoCifrado.setText("Cifrado archivo: " + formatoTiempo(resultado.nanos()));
            estado.setText("Cifrado terminado. Ya puede exportar el archivo .enc.");
        });
    }

    private void mostrarCifrado(ArchivoCifrado resultado) {
        archivoCifrado = resultado;
        datosRecuperados = null;

        tiempoCifrado.setText("Cifrado archivo: -");
        tiempoDescifrado.setText("Descifrado archivo: -");
        vistaRecuperada.mostrar(null, "Recuperada");

        informacionEnc.setText("Cifrado: " + resultado.getAlgoritmo() + " / " + resultado.getModoOperacion());
        hashes.setText("Original:   " + HexFormat.of().formatHex(resultado.getHashOriginal()) + "\nRecuperado: -");
    }

    // Demuestra el cifrado RGB de la imagen original, sin guardar en disco
    private void demostrarRGB() {
        String modo = modoSeleccionado();
        BufferedImage original = imagenOriginal;
        Callable<MotorCriptografico.ResultadoRGB> tarea;
        if (esRSA()) {
            RSA algoritmo = crearRSA(true, true);
            tarea = () -> MotorCriptografico.demostrarRGB(original, algoritmo);
        } else {
            AlgoritmoCifradoBloques algoritmo = crearAlgoritmo();
            tarea = () -> MotorCriptografico.demostrarRGB(original, algoritmo, modo);
        }

        String nombreAlgoritmo = algoritmoSeleccionado();
        String configuracion = nombreAlgoritmo + " / " + modo;

        // Nombre de la imagen cifrada RGB para guardar
        String nombre = archivoOriginal.getName() + "_" + nombreAlgoritmo + "_" + modo + "_rgb.png";
        
        // Ejecutar la demostración en un hilo separado para no bloquear la interfaz
        ejecutar("Procesando componentes RGB...",
                () -> medir(tarea), medicion -> {
            var resultado = medicion.datos();
            imagenRGBCifrada = resultado.imagenCifrada();
            nombreVistaRGB = nombre;
            vistaCifrada.mostrar(imagenRGBCifrada, "Cifrado RGB: " + configuracion);

            if (datosRecuperados == null) vistaRecuperada.mostrar(resultado.imagenRecuperada(), "Recuperada (RGB)");
            validacionRGB.setText("RGB (" + configuracion + "): " + (resultado.hashesCoinciden() ? "SHA-256 coincide" : "SHA-256 NO coincide"));
            estado.setText("Demostración RGB terminada. La vista cifrada no sustituye al archivo .enc.");
        });
    }

    private void descifrarArchivo() {

        ArchivoCifrado cifrado = archivoCifrado;
        if (!cifrado.getAlgoritmo().equals(algoritmoSeleccionado())) {
            throw new IllegalArgumentException("Seleccione " + cifrado.getAlgoritmo() + " y su llave original");
        }

        Callable<byte[]> tarea;
        if (esRSA()) {
            RSA algoritmo = crearRSA(false, true);
            tarea = () -> MotorCriptografico.descifrarArchivo(cifrado, algoritmo);
        } else {
            AlgoritmoCifradoBloques algoritmo = crearAlgoritmo();
            tarea = () -> MotorCriptografico.descifrarArchivo(cifrado, algoritmo);
        }
        datosRecuperados = null;
        tiempoDescifrado.setText("Descifrado archivo: -");
        vistaRecuperada.mostrar(null, "Recuperada");
        
        hashes.setText("Original:   " + HexFormat.of().formatHex(cifrado.getHashOriginal()) + "\nRecuperado: -");

        // Ejecutar el descifrado usando el motor criptográfico en un hilo separado para no bloquear la interfaz
        ejecutar("Descifrando archivo...", () -> {
            var medicion = medir(tarea);

            byte[] datos = medicion.datos();
            BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(datos));

            if (imagen == null) throw new IOException("Los bytes recuperados no corresponden a una imagen legible");
            return new Recuperacion(datos, imagen,
                    HexFormat.of().formatHex(Hash.calcularSHA256(datos)), medicion.nanos());
        }, resultado -> {
            datosRecuperados = resultado.datos();
            tiempoDescifrado.setText("Descifrado archivo: " + formatoTiempo(resultado.nanos()));
            vistaRecuperada.mostrar(resultado.imagen(), "Recuperada (archivo)");
            hashes.setText("Original:   " + HexFormat.of().formatHex(cifrado.getHashOriginal())
                    + "\nRecuperado: " + resultado.hash() + "\nSHA-256: coincide");
            estado.setText("Archivo recuperado y verificado. Puede guardarlo con su formato original.");
        });
    }

    private record Recuperacion(byte[] datos, BufferedImage imagen, String hash, long nanos) { }

    // Mide la llamada al motor, no el tiempo que tarda el usuario ni el guardado.
    private record Medicion<T>(T datos, long nanos) { }

    private <T> Medicion<T> medir(Callable<T> tarea) throws Exception {
        long inicio = System.nanoTime();
        T datos = tarea.call();
        return new Medicion<>(datos, System.nanoTime() - inicio);
    }

    private String formatoTiempo(long nanos) {
        return String.format(Locale.ROOT, "%.3f ms", nanos / 1_000_000.0);
    }

    private void exportarArchivo() {
        File destino = elegirDestino(nombreSeguro(archivoCifrado.getNombreOriginal()) + ".enc");
        if (destino == null) return;

        ArchivoCifrado cifrado = archivoCifrado;

        ejecutar("Exportando archivo...", () -> {
            GestorArchivoCifrado.guardar(destino.getPath(), cifrado);
            return destino;
        }, resultado -> estado.setText("Cifrado guardado: " + resultado.getName()));
    }

    private void guardarImagen() {

        String nombre = nombreSeguro(archivoCifrado.getNombreOriginal());
        int punto = nombre.lastIndexOf('.');

        String sugerencia = punto > 0 ? nombre.substring(0, punto) + "_recuperada" + nombre.substring(punto)
                : nombre + "_recuperada";
        File destino = elegirDestino(sugerencia);
        if (destino == null) return;
        byte[] datos = datosRecuperados;

        ejecutar("Guardando imagen...", () -> {
            Archivos.guardarArchivo(destino.getPath(), datos);
            return destino;
        }, resultado -> estado.setText("Imagen recuperada guardada: " + resultado.getName()));
    }

    private void guardarCifradoRGB() {

        if (imagenRGBCifrada == null) return;
        File destino = elegirDestino(nombreVistaRGB, true);
        if (destino == null) return;

        BufferedImage imagen = imagenRGBCifrada;

        ejecutar("Guardando representación RGB...", () -> {
            if (!ImageIO.write(imagen, "png", destino)) {
                throw new IOException("No se pudo guardar la imagen PNG");
            }
            return destino;
        }, resultado -> estado.setText("Representación RGB guardada: " + resultado.getName()));
    }

    private File elegirDestino(String nombre) {
        return elegirDestino(nombre, false);
    }

    private File elegirDestino(String nombre, boolean png) {
        JFileChooser selector = new JFileChooser();
        if (png) {
            selector.setFileFilter(new FileNameExtensionFilter("Imagen PNG", "png"));
            selector.setAcceptAllFileFilterUsed(false);
        }
        selector.setSelectedFile(new File(nombre));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return null;
        File archivo = selector.getSelectedFile();
        
        if (png && !archivo.getName().toLowerCase().endsWith(".png")) {
            archivo = new File(archivo.getPath() + ".png");
        }
        if (archivo.exists() && JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Sobrescribir?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return null;
        return archivo;
    }

    private String nombreSeguro(String nombre) {
        // Los metadatos importados no deben elegir una ruta fuera del selector.
        String limpio = nombre.replace('\\', '/');
        limpio = limpio.substring(limpio.lastIndexOf('/') + 1);
        return limpio.isBlank() || limpio.equals(".") || limpio.equals("..") ? "imagen" : limpio;
    }

    private String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void consultarRGB() {
        JSpinner x = new JSpinner(new SpinnerNumberModel(0, 0, imagenOriginal.getWidth() - 1, 1));
        JSpinner y = new JSpinner(new SpinnerNumberModel(0, 0, imagenOriginal.getHeight() - 1, 1));
        JPanel campos = new JPanel(new GridLayout(2, 2, 6, 6));
        campos.add(new JLabel("X:")); campos.add(x);
        campos.add(new JLabel("Y:")); campos.add(y);
        if (JOptionPane.showConfirmDialog(this, campos, "Consultar píxel", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        Color color = new Color(imagenOriginal.getRGB((Integer) x.getValue(), (Integer) y.getValue()));
        JOptionPane.showMessageDialog(this, "R: " + color.getRed() + "   G: " + color.getGreen() + "   B: " + color.getBlue());
    }

    private void actualizarBotones() {

        // Habilitar o deshabilitar botones según el estado de la aplicación
        boolean libre = !ocupado;
        abrir.setEnabled(libre);
        importar.setEnabled(libre);
        algoritmos.setEnabled(libre);
        modos.setEnabled(libre && !esRSA());
        bitsAES.setEnabled(libre && "AES".equals(algoritmoSeleccionado()));
        llave.setEnabled(libre);
        generar.setEnabled(libre);
        cargarLlave.setEnabled(libre);
        guardarLlave.setEnabled(libre);
        cifrar.setEnabled(libre && archivoOriginal != null);
        demostrar.setEnabled(libre && imagenOriginal != null);
        consultar.setEnabled(libre && imagenOriginal != null);
        descifrar.setEnabled(libre && archivoCifrado != null);
        exportar.setEnabled(libre && archivoCifrado != null);
        guardar.setEnabled(libre && datosRecuperados != null);
        guardarRGB.setEnabled(libre && imagenRGBCifrada != null);
        limpiar.setEnabled(libre);
        salir.setEnabled(libre);
        progreso.setVisible(ocupado);
        progreso.setIndeterminate(ocupado);
    }

    // Ejecuta una acción y muestra un error si ocurre una excepción
    private void intentar(Runnable accion) {
        try { accion.run(); }
        catch (Exception e) { mostrarError(e); }
    }

    // Muestra un mensaje de error en la barra de estado y un cuadro de diálogo
    private void mostrarError(Throwable e) {
        estado.setText("No se pudo completar la operación.");
        JOptionPane.showMessageDialog(this, e.getMessage() == null ? e.toString() : e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Ejecuta una tarea en segundo plano y maneja el resultado o los errores para no interrumpir el hilo de eventos de Swing
    private <T> void ejecutar(String mensaje, Callable<T> tarea, Consumer<T> resultado) {
        // Indicar operacion en segundo plano
        ocupado = true;
        estado.setText(mensaje);
        actualizarBotones();

        // Ejecutar la tarea en segundo plano
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception { return tarea.call(); }

            // Manejar el resultado o los errores en el hilo de eventos de Swing
            @Override
            protected void done() {
                try { 
                    resultado.accept(get()); 
                } catch (ExecutionException e) { 
                    mostrarError(e.getCause()); 
                } catch (InterruptedException e) { 
                    Thread.currentThread().interrupt(); 
                    mostrarError(e); 
                } catch (RuntimeException e) { 
                    mostrarError(e); 
                } finally { 
                    ocupado = false; 
                    actualizarBotones(); 
                }
            }
        }.execute();
    }
}
