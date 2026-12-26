package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Campo de texto redondeado con texto de ayuda, estado de error y lupa opcional.
 */
class CampoTexto extends JTextField {

    private final String ayuda;
    private final boolean conLupa;
    private boolean error;

    CampoTexto(String ayuda) {
        this(ayuda, false);
    }

    CampoTexto(String ayuda, boolean conLupa) {
        this.ayuda = ayuda;
        this.conLupa = conLupa;
        setOpaque(false);
        setFont(Tema.fuente(Font.PLAIN, 14f));
        setForeground(Tema.TEXTO);
        setCaretColor(Tema.TEXTO);
        setSelectionColor(Tema.ACENTO_SUAVE);
        setSelectedTextColor(Tema.TEXTO);
        setBorder(new EmptyBorder(9, conLupa ? 36 : 12, 9, 12));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                setError(false);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                setError(false);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
    }

    void setError(boolean error) {
        if (this.error != error) {
            this.error = error;
            repaint();
        }
    }

    /** Limita la longitud del contenido y, opcionalmente, admite solo dígitos (también al pegar). */
    CampoTexto limitar(int longitudMaxima, boolean soloDigitos) {
        ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, texto, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int largo, String texto, AttributeSet attr)
                    throws BadLocationException {
                String limpio = texto == null ? "" : texto;
                if (soloDigitos) {
                    limpio = limpio.replaceAll("\\D", "");
                }
                if (fb.getDocument().getLength() - largo + limpio.length() > longitudMaxima
                        || (soloDigitos && texto != null && limpio.length() != texto.length() && limpio.isEmpty())) {
                    Toolkit.getDefaultToolkit().beep();
                    return;
                }
                super.replace(fb, offset, largo, limpio, attr);
            }
        });
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.setColor(isEditable() && isEnabled() ? Tema.SUPERFICIE : Tema.FONDO);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), Tema.RADIO, Tema.RADIO));

        if (conLupa) {
            int cy = getHeight() / 2;
            g2.setColor(Tema.TEXTO_TENUE);
            g2.setStroke(Tema.trazo(1.6f));
            g2.draw(new Ellipse2D.Float(13, cy - 7, 11, 11));
            g2.draw(new Line2D.Float(22, cy + 2, 26, cy + 6));
        }
        g2.dispose();

        super.paintComponent(g);

        if (getText().isEmpty() && ayuda != null) {
            Graphics2D g3 = (Graphics2D) g.create();
            Tema.suavizar(g3);
            g3.setFont(getFont());
            g3.setColor(Tema.TEXTO_TENUE);
            Insets in = getInsets();
            FontMetrics fm = g3.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g3.drawString(ayuda, in.left, y);
            g3.dispose();
        }
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        boolean foco = isFocusOwner() && isEditable();
        Color color = error ? Tema.PELIGRO : foco ? Tema.ACENTO : Tema.BORDE;
        if (foco || error) {
            Color halo = error ? Tema.PELIGRO : Tema.ACENTO;
            g2.setColor(new Color(halo.getRed(), halo.getGreen(), halo.getBlue(), 40));
            g2.setStroke(Tema.trazo(3f));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, getWidth() - 3f, getHeight() - 3f, Tema.RADIO, Tema.RADIO));
        }
        g2.setColor(color);
        g2.setStroke(Tema.trazo(1f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, Tema.RADIO, Tema.RADIO));
        g2.dispose();
    }
}
