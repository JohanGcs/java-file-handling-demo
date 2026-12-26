package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Colores, tipografía y utilidades visuales compartidas por toda la interfaz.
 */
final class Tema {

    static final Color FONDO = new Color(0xF4F5F7);
    static final Color SUPERFICIE = Color.WHITE;
    static final Color BORDE = new Color(0xE2E4E9);
    static final Color BORDE_FUERTE = new Color(0xC9CDD4);
    static final Color TEXTO = new Color(0x1F2329);
    static final Color TEXTO_SECUNDARIO = new Color(0x6B7280);
    static final Color TEXTO_TENUE = new Color(0xA0A6B0);
    static final Color ACENTO = new Color(0x2F5BEA);
    static final Color ACENTO_HOVER = new Color(0x2449C9);
    static final Color ACENTO_SUAVE = new Color(0xEAF0FF);
    static final Color PELIGRO = new Color(0xD93025);
    static final Color PELIGRO_SUAVE = new Color(0xFDECEA);
    static final Color EXITO = new Color(0x1E8E3E);
    static final Color FILA_HOVER = new Color(0xF7F8FA);

    static final int RADIO = 10;

    private static final String FAMILIA = elegirFamilia();

    private Tema() {
    }

    static Font fuente(int estilo, float tamano) {
        return new Font(FAMILIA, estilo, 12).deriveFont(tamano);
    }

    static void aplicarGlobal() {
        Font base = fuente(Font.PLAIN, 13f);
        for (String clave : new String[] {"OptionPane.messageFont", "OptionPane.buttonFont", "ToolTip.font",
                "Label.font", "Button.font", "TextField.font", "FileChooser.listFont"}) {
            UIManager.put(clave, base);
        }
    }

    static void suavizar(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static JLabel etiqueta(String texto, int estilo, float tamano, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(estilo, tamano));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    /** Barra de desplazamiento fina y redondeada, sin flechas. */
    static void estilizar(JScrollPane scroll) {
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.getViewport().setBackground(SUPERFICIE);
        scroll.getVerticalScrollBar().setUI(new BarraFina());
        scroll.getHorizontalScrollBar().setUI(new BarraFina());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
    }

    /** Icono de la aplicación dibujado por código: no depende de archivos de imagen externos. */
    static Image icono(int tam) {
        BufferedImage img = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        suavizar(g2);
        g2.setColor(ACENTO);
        g2.fill(new RoundRectangle2D.Float(0, 0, tam, tam, tam * 0.45f, tam * 0.45f));
        g2.setColor(Color.WHITE);
        float cabeza = tam * 0.28f;
        g2.fill(new Ellipse2D.Float((tam - cabeza) / 2f, tam * 0.2f, cabeza, cabeza));
        float ancho = tam * 0.52f;
        g2.fill(new RoundRectangle2D.Float((tam - ancho) / 2f, tam * 0.54f, ancho, tam * 0.3f, ancho * 0.6f, ancho * 0.6f));
        g2.dispose();
        return img;
    }

    static List<Image> iconos() {
        return Arrays.asList(icono(16), icono(32), icono(48), icono(64));
    }

    private static String elegirFamilia() {
        List<String> disponibles = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String candidata : new String[] {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Ubuntu", "Noto Sans"}) {
            if (disponibles.contains(candidata)) {
                return candidata;
            }
        }
        return Font.SANS_SERIF;
    }

    private static final class BarraFina extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = BORDE_FUERTE;
            trackColor = SUPERFICIE;
        }

        @Override
        protected JButton createDecreaseButton(int orientacion) {
            return botonVacio();
        }

        @Override
        protected JButton createIncreaseButton(int orientacion) {
            return botonVacio();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(SUPERFICIE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            suavizar(g2);
            g2.setColor(isDragging || isThumbRollover() ? TEXTO_TENUE : BORDE_FUERTE);
            boolean vertical = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            int x = r.x + (vertical ? 2 : 0);
            int y = r.y + (vertical ? 0 : 2);
            int w = r.width - (vertical ? 4 : 0);
            int h = r.height - (vertical ? 0 : 4);
            int arco = Math.min(w, h);
            g2.fillRoundRect(x, y, w, h, arco, arco);
            g2.dispose();
        }

        private static JButton botonVacio() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
    }

    /** Trazo de 1 px alineado a píxel para bordes nítidos. */
    static BasicStroke trazo(float grosor) {
        return new BasicStroke(grosor);
    }
}
