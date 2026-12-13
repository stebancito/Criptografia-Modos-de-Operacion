package interfazgrafica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;


// Panel personalizado para mostrar una imagen
public class PanelImagen extends JPanel {
    private BufferedImage imagen;
    private final JLabel titulo;
    private final JLabel informacion = new JLabel("Sin imagen", SwingConstants.CENTER);
    private final JPanel lienzo = new JPanel() {

        // Sobrescribir el método paintComponent para dibujar la imagen escalada
        @Override
        protected void paintComponent(Graphics g) {
            
            super.paintComponent(g);
            if (imagen == null) {
                String texto = "Sin imagen";
                g.setColor(Color.GRAY);
                g.drawString(texto, (getWidth() - g.getFontMetrics().stringWidth(texto)) / 2, getHeight() / 2);
                return;
            }
            double escala = Math.min((double) getWidth() / imagen.getWidth(), (double) getHeight() / imagen.getHeight());
            int ancho = (int) (imagen.getWidth() * escala);
            int alto = (int) (imagen.getHeight() * escala);
            
            // Usar Graphics2D para dibujar la imagen
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(imagen, (getWidth() - ancho) / 2, (getHeight() - alto) / 2, ancho, alto, null);
            g2.dispose();
        }
    };

    public PanelImagen(String nombre) {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        titulo = new JLabel(nombre, SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD));
        lienzo.setPreferredSize(new Dimension(230, 240));
        lienzo.setBackground(new Color(238, 240, 242));
        add(titulo, BorderLayout.NORTH);
        add(lienzo, BorderLayout.CENTER);
        add(informacion, BorderLayout.SOUTH);
    }


    // Actualizar la imagen mostrada en el panel
    public void mostrar(BufferedImage imagen, String nombre) {
        this.imagen = imagen;
        titulo.setText(nombre);
        informacion.setText(imagen == null ? "Sin imagen" :
                imagen.getWidth() + " x " + imagen.getHeight() + " px");
        lienzo.repaint();
    }
}
