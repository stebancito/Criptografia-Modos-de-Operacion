package interfazgrafica;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        // Hilo encardo de procesar eventos y actualizar la interfaz
        SwingUtilities.invokeLater(() -> {
            try {
                // Establecer la apariencia de la interfaz usandola del sistema operativo
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
                e.printStackTrace();
            }
            // Iniciar la interfaz gráfica en el hilo de eventos de Swing
            new VentanaPrincipal().setVisible(true);
        });
    }
}
