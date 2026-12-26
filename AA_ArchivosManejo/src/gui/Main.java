package gui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si falla se usa el aspecto por defecto de Swing.
            }
            Tema.aplicarGlobal();
            new VistaRegistro().setVisible(true);
        });
    }
}
