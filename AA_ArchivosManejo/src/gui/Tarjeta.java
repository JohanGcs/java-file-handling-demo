package gui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Panel blanco con borde suave y esquinas redondeadas.
 */
class Tarjeta extends JPanel {

    private static final int RADIO = 14;

    Tarjeta(LayoutManager layout, int relleno) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(relleno, relleno, relleno, relleno));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.setColor(Tema.SUPERFICIE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), RADIO, RADIO));
        g2.setColor(Tema.BORDE);
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, RADIO, RADIO));
        g2.dispose();
    }
}
