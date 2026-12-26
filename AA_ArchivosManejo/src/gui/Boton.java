package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.RoundRectangle2D;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * Botón plano con esquinas redondeadas y estados hover, pulsado, foco y deshabilitado.
 */
class Boton extends JButton {

    enum Estilo { PRIMARIO, SECUNDARIO, PELIGRO }

    /** Margen exterior reservado para el anillo de foco. */
    private static final int MARGEN = 2;

    private final Estilo estilo;

    Boton(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setFont(Tema.fuente(Font.BOLD, 13f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9 + MARGEN, 16 + MARGEN, 9 + MARGEN, 16 + MARGEN));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        return new Dimension(fm.stringWidth(getText()) + in.left + in.right, fm.getHeight() + in.top + in.bottom);
    }

    @Override
    protected void paintComponent(Graphics g) {
        ButtonModel modelo = getModel();
        boolean activo = isEnabled();
        boolean hover = activo && modelo.isRollover();
        boolean pulsado = activo && modelo.isPressed() && modelo.isArmed();

        Color fondo;
        Color borde = null;
        Color texto;
        switch (estilo) {
            case PRIMARIO:
                fondo = pulsado || hover ? Tema.ACENTO_HOVER : Tema.ACENTO;
                texto = Color.WHITE;
                if (!activo) {
                    fondo = Tema.BORDE;
                    texto = Tema.TEXTO_TENUE;
                }
                break;
            case PELIGRO:
                fondo = pulsado ? new Color(0xF9D3CF) : hover ? Tema.PELIGRO_SUAVE : Tema.SUPERFICIE;
                borde = activo ? new Color(0xF3B8B2) : Tema.BORDE;
                texto = activo ? Tema.PELIGRO : Tema.TEXTO_TENUE;
                break;
            default:
                fondo = pulsado ? Tema.BORDE : hover ? Tema.FILA_HOVER : Tema.SUPERFICIE;
                borde = hover ? Tema.BORDE_FUERTE : Tema.BORDE;
                texto = activo ? Tema.TEXTO : Tema.TEXTO_TENUE;
                break;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        float w = getWidth() - 2f * MARGEN;
        float h = getHeight() - 2f * MARGEN;

        if (isFocusOwner()) {
            g2.setColor(new Color(Tema.ACENTO.getRed(), Tema.ACENTO.getGreen(), Tema.ACENTO.getBlue(), 70));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), Tema.RADIO + 4, Tema.RADIO + 4));
        }

        g2.setColor(fondo);
        g2.fill(new RoundRectangle2D.Float(MARGEN, MARGEN, w, h, Tema.RADIO, Tema.RADIO));
        if (borde != null) {
            g2.setColor(borde);
            g2.draw(new RoundRectangle2D.Float(MARGEN + 0.5f, MARGEN + 0.5f, w - 1, h - 1, Tema.RADIO, Tema.RADIO));
        }

        g2.setFont(getFont());
        g2.setColor(texto);
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
