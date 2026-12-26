package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import java.util.prefs.Preferences;

import logica.GestorRegistros;
import logica.Registro;
import logica.ValidacionException;

/**
 * Ventana principal: formulario a la izquierda y tabla de registros con búsqueda a la derecha.
 */
public class VistaRegistro extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Ruta usada por la versión anterior del programa; se abre automáticamente si existe. */
    private static final Path ARCHIVO_ANTERIOR = Paths.get("C:\\Temporal\\archivo7.txt");
    private static final Path ARCHIVO_PREDETERMINADO =
            Paths.get(System.getProperty("user.home"), "RegistroDatos", "registros.dat");
    private static final String PREF_ARCHIVO = "ultimoArchivo";

    private static final int COL_CLAVE = 0;
    private static final int COL_EDAD = 3;

    private final GestorRegistros gestor = new GestorRegistros();
    private final Preferences preferencias = Preferences.userNodeForPackage(VistaRegistro.class);

    private final CampoTexto txtClave = new CampoTexto("Ej. 1024").limitar(9, true);
    private final CampoTexto txtNombre = new CampoTexto("Nombre").limitar(GestorRegistros.LONGITUD_MAXIMA_TEXTO, false);
    private final CampoTexto txtApellido = new CampoTexto("Apellido").limitar(GestorRegistros.LONGITUD_MAXIMA_TEXTO, false);
    private final CampoTexto txtEdad = new CampoTexto("Ej. 21").limitar(3, true);
    private final CampoTexto txtBuscar = new CampoTexto("Buscar por clave, nombre o apellido", true);

    private final JLabel lblTituloFormulario = Tema.etiqueta("Nuevo registro", Font.BOLD, 17f, Tema.TEXTO);
    private final JLabel lblSubtituloFormulario =
            Tema.etiqueta("Completa los datos y pulsa Enter.", Font.PLAIN, 12.5f, Tema.TEXTO_SECUNDARIO);
    private final JLabel lblMensaje = Tema.etiqueta(" ", Font.PLAIN, 12.5f, Tema.TEXTO_SECUNDARIO);
    private final JLabel lblRuta = Tema.etiqueta(" ", Font.PLAIN, 12.5f, Tema.TEXTO_SECUNDARIO);
    private final JLabel lblConteo = Tema.etiqueta(" ", Font.PLAIN, 12.5f, Tema.TEXTO_SECUNDARIO);
    private final JLabel lblResumen = Tema.etiqueta(" ", Font.PLAIN, 12f, Tema.TEXTO_SECUNDARIO);

    private final Boton btnGuardar = new Boton("Agregar registro", Boton.Estilo.PRIMARIO);
    private final Boton btnLimpiar = new Boton("Limpiar", Boton.Estilo.SECUNDARIO);
    private final Boton btnEliminar = new Boton("Eliminar", Boton.Estilo.PELIGRO);

    private final ModeloTabla modelo = new ModeloTabla();
    private final TablaRegistros tabla = new TablaRegistros(modelo);
    private final TableRowSorter<ModeloTabla> ordenador = new TableRowSorter<>(modelo);
    private final Timer temporizadorMensaje = new Timer(5000, e -> lblMensaje.setText(" "));

    /** Clave del registro que se está editando, o null si el formulario está en modo "nuevo". */
    private Integer claveEnEdicion;
    private boolean refrescando;

    public VistaRegistro() {
        setTitle("Registro de personas");
        setIconImages(Tema.iconos());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 20));
        raiz.setBackground(Tema.FONDO);
        raiz.setBorder(new EmptyBorder(24, 28, 16, 28));
        raiz.add(construirEncabezado(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(20, 0));
        centro.setOpaque(false);
        centro.add(construirFormulario(), BorderLayout.WEST);
        centro.add(construirPanelTabla(), BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(construirPie(), BorderLayout.SOUTH);
        setContentPane(raiz);

        configurarAtajos();
        temporizadorMensaje.setRepeats(false);

        setSize(1080, 700);
        setMinimumSize(new Dimension(920, 660));
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                txtClave.requestFocusInWindow();
            }
        });

        abrirInicial();
        limpiarFormulario();
    }

    // ------------------------------------------------------------------ construcción de la interfaz

    private JComponent construirEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout(14, 0));
        encabezado.setOpaque(false);

        JLabel logo = new JLabel(new ImageIcon(Tema.icono(40)));
        encabezado.add(logo, BorderLayout.WEST);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(Tema.etiqueta("Registro de personas", Font.BOLD, 21f, Tema.TEXTO));
        textos.add(lblRuta);
        encabezado.add(textos, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        Boton btnAbrir = new Boton("Abrir archivo…", Boton.Estilo.SECUNDARIO);
        Boton btnExportar = new Boton("Exportar CSV", Boton.Estilo.SECUNDARIO);
        btnAbrir.setToolTipText("Abrir o crear otro archivo de registros (Ctrl+O)");
        btnExportar.setToolTipText("Guardar una copia de los registros en formato CSV (Excel)");
        btnAbrir.addActionListener(e -> abrirArchivo());
        btnExportar.addActionListener(e -> exportarCsv());
        acciones.add(btnAbrir);
        acciones.add(btnExportar);

        JPanel envoltorio = new JPanel(new GridBagLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(acciones);
        encabezado.add(envoltorio, BorderLayout.EAST);
        return encabezado;
    }

    private JComponent construirFormulario() {
        Tarjeta tarjeta = new Tarjeta(new GridBagLayout(), 24);
        tarjeta.setPreferredSize(new Dimension(320, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        tarjeta.add(lblTituloFormulario, c);
        c.gridy++;
        c.insets = new Insets(4, 0, 20, 0);
        tarjeta.add(lblSubtituloFormulario, c);

        JPanel fila = new JPanel(new GridLayout(1, 2, 12, 0));
        fila.setOpaque(false);
        fila.add(campoConEtiqueta("Clave", txtClave));
        fila.add(campoConEtiqueta("Edad", txtEdad));
        c.gridy++;
        c.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(fila, c);
        agregarCampo(tarjeta, c, "Nombre", txtNombre);
        agregarCampo(tarjeta, c, "Apellido", txtApellido);

        c.gridy++;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(new JLabel(), c);

        c.gridy++;
        c.weighty = 0;
        c.insets = new Insets(0, 0, 12, 0);
        lblMensaje.setVerticalAlignment(SwingConstants.TOP);
        lblMensaje.setPreferredSize(new Dimension(10, 36));
        tarjeta.add(lblMensaje, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 8, 0);
        tarjeta.add(btnGuardar, c);

        JPanel secundarios = new JPanel(new GridLayout(1, 2, 8, 0));
        secundarios.setOpaque(false);
        secundarios.add(btnLimpiar);
        secundarios.add(btnEliminar);
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(secundarios, c);

        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.setToolTipText("Vaciar el formulario (Esc)");
        btnEliminar.setToolTipText("Eliminar el registro seleccionado (Supr)");

        for (CampoTexto campo : new CampoTexto[] {txtClave, txtNombre, txtApellido, txtEdad}) {
            campo.addActionListener(e -> guardar());
        }
        return tarjeta;
    }

    private static void agregarCampo(JPanel panel, GridBagConstraints c, String texto, CampoTexto campo) {
        c.gridy++;
        c.insets = new Insets(0, 0, 14, 0);
        panel.add(campoConEtiqueta(texto, campo), c);
    }

    private static JPanel campoConEtiqueta(String texto, CampoTexto campo) {
        JPanel bloque = new JPanel(new BorderLayout(0, 6));
        bloque.setOpaque(false);
        JLabel etiqueta = Tema.etiqueta(texto, Font.BOLD, 12.5f, Tema.TEXTO);
        etiqueta.setLabelFor(campo);
        bloque.add(etiqueta, BorderLayout.NORTH);
        bloque.add(campo, BorderLayout.CENTER);
        return bloque;
    }

    private JComponent construirPanelTabla() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 14), 20);

        JPanel barra = new JPanel(new BorderLayout(16, 0));
        barra.setOpaque(false);
        barra.add(txtBuscar, BorderLayout.CENTER);
        barra.add(lblConteo, BorderLayout.EAST);
        txtBuscar.getDocument().addDocumentListener(new CambioDocumento(this::filtrar));
        txtBuscar.addActionListener(e -> {
            if (tabla.getRowCount() > 0) {
                tabla.setRowSelectionInterval(0, 0);
                tabla.requestFocusInWindow();
            }
        });
        tarjeta.add(barra, BorderLayout.NORTH);

        tabla.setRowSorter(ordenador);
        ordenador.setSortKeys(List.of(new RowSorter.SortKey(COL_CLAVE, SortOrder.ASCENDING)));
        ordenador.addRowSorterListener(e -> tabla.getTableHeader().repaint());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !refrescando) {
                seleccionCambiada();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        Tema.estilizar(scroll);
        tarjeta.add(scroll, BorderLayout.CENTER);
        return tarjeta;
    }

    private JComponent construirPie() {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(Tema.etiqueta("Enter guarda  ·  Esc limpia  ·  Supr elimina  ·  Ctrl+F busca",
                Font.PLAIN, 12f, Tema.TEXTO_TENUE), BorderLayout.WEST);
        pie.add(lblResumen, BorderLayout.EAST);
        return pie;
    }

    private void configurarAtajos() {
        JComponent raiz = getRootPane();
        atajo(raiz, JComponent.WHEN_IN_FOCUSED_WINDOW, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escape", () -> {
            if (txtBuscar.isFocusOwner() && !txtBuscar.getText().isEmpty()) {
                txtBuscar.setText("");
            } else {
                limpiarFormulario();
            }
        });
        atajo(raiz, JComponent.WHEN_IN_FOCUSED_WINDOW, KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK),
                "buscar", () -> {
                    txtBuscar.requestFocusInWindow();
                    txtBuscar.selectAll();
                });
        atajo(raiz, JComponent.WHEN_IN_FOCUSED_WINDOW, KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK),
                "abrir", this::abrirArchivo);
        atajo(tabla, JComponent.WHEN_FOCUSED, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "eliminar", () -> {
            if (claveEnEdicion != null) {
                eliminar();
            }
        });
    }

    private static void atajo(JComponent componente, int condicion, KeyStroke tecla, String nombre, Runnable accion) {
        componente.getInputMap(condicion).put(tecla, nombre);
        componente.getActionMap().put(nombre, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    // ------------------------------------------------------------------ acciones

    private void guardar() {
        limpiarErrores();
        Integer clave = claveEnEdicion != null ? claveEnEdicion : leerEntero(txtClave, "La clave es obligatoria.");
        if (clave == null) {
            return;
        }
        Integer edad = leerEntero(txtEdad, "La edad es obligatoria.");
        if (edad == null) {
            return;
        }
        try {
            if (claveEnEdicion == null) {
                gestor.agregar(clave, txtNombre.getText(), txtApellido.getText(), edad);
                refrescarTabla(null);
                limpiarFormulario();
                mostrarFila(clave);
                mostrarMensaje("Registro " + clave + " agregado.", false);
            } else {
                gestor.actualizar(clave, txtNombre.getText(), txtApellido.getText(), edad);
                refrescarTabla(clave);
                mostrarMensaje("Cambios guardados.", false);
            }
        } catch (ValidacionException ex) {
            CampoTexto campo = campoDe(ex.getCampo());
            campo.setError(true);
            campo.requestFocusInWindow();
            mostrarMensaje(ex.getMessage(), true);
        } catch (IOException | IllegalStateException ex) {
            mostrarMensaje("No se pudo guardar: " + ex.getMessage(), true);
        }
    }

    private void eliminar() {
        if (claveEnEdicion == null) {
            return;
        }
        Registro registro = gestor.buscar(claveEnEdicion).orElse(null);
        if (registro == null) {
            limpiarFormulario();
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el registro de " + registro.getNombreCompleto() + " (clave " + registro.getClave() + ")?\n"
                        + "Esta acción no se puede deshacer.",
                "Eliminar registro", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestor.eliminar(registro.getClave());
            limpiarFormulario();
            refrescarTabla(null);
            mostrarMensaje("Registro " + registro.getClave() + " eliminado.", false);
        } catch (IOException | IllegalStateException | ValidacionException ex) {
            mostrarMensaje("No se pudo eliminar: " + ex.getMessage(), true);
        }
    }

    private void limpiarFormulario() {
        claveEnEdicion = null;
        refrescando = true;
        tabla.clearSelection();
        refrescando = false;
        for (CampoTexto campo : new CampoTexto[] {txtClave, txtNombre, txtApellido, txtEdad}) {
            campo.setText("");
        }
        limpiarErrores();
        txtClave.setEditable(true);
        txtClave.setFocusable(true);
        lblTituloFormulario.setText("Nuevo registro");
        lblSubtituloFormulario.setText("Completa los datos y pulsa Enter.");
        btnGuardar.setText("Agregar registro");
        btnEliminar.setEnabled(false);
        txtClave.requestFocusInWindow();
    }

    private void seleccionCambiada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Registro r = modelo.get(tabla.convertRowIndexToModel(fila));
        claveEnEdicion = r.getClave();
        txtClave.setText(String.valueOf(r.getClave()));
        txtNombre.setText(r.getNombre());
        txtApellido.setText(r.getApellido());
        txtEdad.setText(String.valueOf(r.getEdad()));
        limpiarErrores();
        txtClave.setEditable(false);
        txtClave.setFocusable(false);
        lblTituloFormulario.setText("Editar registro");
        lblSubtituloFormulario.setText("La clave no se puede modificar.");
        btnGuardar.setText("Guardar cambios");
        btnEliminar.setEnabled(true);
    }

    private void abrirInicial() {
        String guardada = preferencias.get(PREF_ARCHIVO, null);
        Path ruta;
        if (guardada != null) {
            ruta = Paths.get(guardada);
        } else if (Files.exists(ARCHIVO_ANTERIOR)) {
            ruta = ARCHIVO_ANTERIOR;
        } else {
            ruta = ARCHIVO_PREDETERMINADO;
        }
        if (!cargarArchivo(ruta) && !ruta.equals(ARCHIVO_PREDETERMINADO)) {
            lblRuta.setText("No se pudo abrir " + ruta + ". Usa \"Abrir archivo…\" para elegir otro.");
        }
    }

    private void abrirArchivo() {
        JFileChooser selector = crearSelector();
        selector.setDialogTitle("Abrir o crear archivo de registros");
        selector.setApproveButtonText("Abrir");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos de registros (*.dat, *.txt)", "dat", "txt"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path ruta = selector.getSelectedFile().toPath();
        if (cargarArchivo(ruta)) {
            limpiarFormulario();
            txtBuscar.setText("");
            int total = gestor.getRegistros().size();
            mostrarMensaje(Files.exists(ruta)
                    ? "Archivo abierto: " + total + (total == 1 ? " registro." : " registros.")
                    : "Archivo nuevo. Se creará al guardar el primer registro.", false);
        }
    }

    private boolean cargarArchivo(Path ruta) {
        try {
            gestor.cargar(ruta);
            preferencias.put(PREF_ARCHIVO, ruta.toAbsolutePath().toString());
            lblRuta.setText(ruta.toAbsolutePath().toString());
            lblRuta.setToolTipText(ruta.toAbsolutePath().toString());
            refrescarTabla(null);
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo:\n" + ruta + "\n\n" + ex.getMessage(),
                    "Error al abrir", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void exportarCsv() {
        if (gestor.getRegistros().isEmpty()) {
            mostrarMensaje("No hay registros para exportar.", true);
            return;
        }
        JFileChooser selector = crearSelector();
        selector.setDialogTitle("Exportar a CSV");
        selector.setFileFilter(new FileNameExtensionFilter("CSV (*.csv)", "csv"));
        selector.setSelectedFile(new java.io.File(selector.getCurrentDirectory(), "registros.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path ruta = selector.getSelectedFile().toPath();
        if (!ruta.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            ruta = ruta.resolveSibling(ruta.getFileName() + ".csv");
        }
        if (Files.exists(ruta) && JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Reemplazarlo?",
                "Exportar a CSV", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            persistencia.Archivo.exportarCsv(ruta, gestor.getRegistros());
            mostrarMensaje("Exportado a " + ruta.getFileName() + ".", false);
        } catch (IOException ex) {
            mostrarMensaje("No se pudo exportar: " + ex.getMessage(), true);
        }
    }

    private JFileChooser crearSelector() {
        JFileChooser selector = new JFileChooser();
        Path actual = gestor.getArchivo();
        if (actual != null && actual.toAbsolutePath().getParent() != null
                && Files.isDirectory(actual.toAbsolutePath().getParent())) {
            selector.setCurrentDirectory(actual.toAbsolutePath().getParent().toFile());
        }
        return selector;
    }

    // ------------------------------------------------------------------ utilidades

    private void filtrar() {
        String consulta = normalizar(txtBuscar.getText().trim());
        if (consulta.isEmpty()) {
            ordenador.setRowFilter(null);
        } else {
            ordenador.setRowFilter(new RowFilter<ModeloTabla, Integer>() {
                @Override
                public boolean include(Entry<? extends ModeloTabla, ? extends Integer> fila) {
                    for (int col = 0; col < COL_EDAD; col++) {
                        if (normalizar(fila.getStringValue(col)).contains(consulta)) {
                            return true;
                        }
                    }
                    return false;
                }
            });
        }
        actualizarResumen();
    }

    /** Minúsculas y sin tildes, para que "jose" encuentre "José". */
    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private void refrescarTabla(Integer claveSeleccionada) {
        refrescando = true;
        try {
            modelo.fireTableDataChanged();
            if (claveSeleccionada != null) {
                int indice = modelo.indiceDe(claveSeleccionada);
                if (indice >= 0) {
                    int vista = tabla.convertRowIndexToView(indice);
                    if (vista >= 0) {
                        tabla.setRowSelectionInterval(vista, vista);
                    }
                }
            }
        } finally {
            refrescando = false;
        }
        actualizarResumen();
    }

    private void mostrarFila(int clave) {
        int indice = modelo.indiceDe(clave);
        if (indice < 0) {
            return;
        }
        int vista = tabla.convertRowIndexToView(indice);
        if (vista >= 0) {
            tabla.scrollRectToVisible(tabla.getCellRect(vista, 0, true));
            tabla.resaltar(vista);
        }
    }

    private void actualizarResumen() {
        int total = modelo.getRowCount();
        int visibles = tabla.getRowCount();
        lblConteo.setText(visibles == total ? total + (total == 1 ? " registro" : " registros")
                : visibles + " de " + total);
        lblResumen.setText(total == 0 ? " "
                : String.format(Locale.forLanguageTag("es"), "Edad promedio: %.1f años", gestor.edadPromedio()));
    }

    private Integer leerEntero(CampoTexto campo, String mensajeVacio) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            campo.setError(true);
            campo.requestFocusInWindow();
            mostrarMensaje(mensajeVacio, true);
            return null;
        }
        return Integer.valueOf(texto); // El filtro del campo garantiza dígitos y como máximo 9 cifras.
    }

    private CampoTexto campoDe(ValidacionException.Campo campo) {
        switch (campo) {
            case CLAVE:
                return txtClave;
            case NOMBRE:
                return txtNombre;
            case APELLIDO:
                return txtApellido;
            default:
                return txtEdad;
        }
    }

    private void limpiarErrores() {
        for (CampoTexto campo : new CampoTexto[] {txtClave, txtNombre, txtApellido, txtEdad}) {
            campo.setError(false);
        }
    }

    private void mostrarMensaje(String texto, boolean error) {
        lblMensaje.setForeground(error ? Tema.PELIGRO : Tema.EXITO);
        lblMensaje.setText("<html>" + escaparHtml(texto) + "</html>");
        temporizadorMensaje.restart();
    }

    private static String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ------------------------------------------------------------------ tabla

    private final class ModeloTabla extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] columnas = {"Clave", "Nombre", "Apellido", "Edad"};

        Registro get(int fila) {
            return gestor.getRegistros().get(fila);
        }

        int indiceDe(int clave) {
            List<Registro> lista = gestor.getRegistros();
            for (int i = 0; i < lista.size(); i++) {
                if (lista.get(i).getClave() == clave) {
                    return i;
                }
            }
            return -1;
        }

        @Override
        public int getRowCount() {
            return gestor.getRegistros().size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int columna) {
            return columnas[columna];
        }

        @Override
        public Class<?> getColumnClass(int columna) {
            return columna == COL_CLAVE || columna == COL_EDAD ? Integer.class : String.class;
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            Registro r = get(fila);
            switch (columna) {
                case 0:
                    return r.getClave();
                case 1:
                    return r.getNombre();
                case 2:
                    return r.getApellido();
                default:
                    return r.getEdad();
            }
        }
    }

    private final class TablaRegistros extends JTable {
        private static final long serialVersionUID = 1L;
        private int filaHover = -1;
        private int filaResaltada = -1;
        private final Timer quitarResaltado = new Timer(1600, e -> {
            filaResaltada = -1;
            repaint();
        });

        TablaRegistros(ModeloTabla modelo) {
            super(modelo);
            setFont(Tema.fuente(Font.PLAIN, 13.5f));
            setForeground(Tema.TEXTO);
            setBackground(Tema.SUPERFICIE);
            setRowHeight(40);
            setShowGrid(false);
            setIntercellSpacing(new Dimension(0, 0));
            setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            setFillsViewportHeight(true);
            setBorder(null);
            quitarResaltado.setRepeats(false);

            Renderizador celdas = new Renderizador();
            setDefaultRenderer(Object.class, celdas);
            setDefaultRenderer(Integer.class, celdas);
            setDefaultRenderer(String.class, celdas);

            JTableHeader encabezado = getTableHeader();
            encabezado.setReorderingAllowed(false);
            encabezado.setBackground(Tema.SUPERFICIE);
            encabezado.setPreferredSize(new Dimension(0, 38));
            encabezado.setDefaultRenderer(this::renderizarEncabezado);

            getColumnModel().getColumn(COL_CLAVE).setPreferredWidth(90);
            getColumnModel().getColumn(COL_CLAVE).setMaxWidth(140);
            getColumnModel().getColumn(COL_EDAD).setPreferredWidth(80);
            getColumnModel().getColumn(COL_EDAD).setMaxWidth(110);

            MouseAdapter raton = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int fila = rowAtPoint(e.getPoint());
                    if (fila != filaHover) {
                        filaHover = fila;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    filaHover = -1;
                    repaint();
                }
            };
            addMouseListener(raton);
            addMouseMotionListener(raton);
        }

        void resaltar(int fila) {
            filaResaltada = fila;
            repaint();
            quitarResaltado.restart();
        }

        private Component renderizarEncabezado(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
            String texto = valor.toString().toUpperCase(Locale.ROOT);
            List<? extends RowSorter.SortKey> claves = ordenador.getSortKeys();
            if (!claves.isEmpty() && claves.get(0).getColumn() == convertColumnIndexToModel(col)) {
                texto += claves.get(0).getSortOrder() == SortOrder.ASCENDING ? "  ↑" : "  ↓";
            }
            JLabel etiqueta = Tema.etiqueta(texto, Font.BOLD, 11.5f, Tema.TEXTO_SECUNDARIO);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(Tema.SUPERFICIE);
            etiqueta.setHorizontalAlignment(convertColumnIndexToModel(col) == COL_EDAD ? SwingConstants.CENTER
                    : SwingConstants.LEADING);
            etiqueta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE), new EmptyBorder(0, 14, 0, 14)));
            return etiqueta;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getRowCount() > 0) {
                return;
            }
            String mensaje = modelo.getRowCount() == 0 ? "Aún no hay registros" : "Sin resultados";
            String detalle = modelo.getRowCount() == 0 ? "Los registros que agregues aparecerán aquí."
                    : "Prueba con otro nombre, apellido o clave.";
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            int altoVisible = getParent() != null ? getParent().getHeight() : getHeight();
            g2.setFont(Tema.fuente(Font.BOLD, 15f));
            g2.setColor(Tema.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            int y = altoVisible / 2 - 6;
            g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, y);
            g2.setFont(Tema.fuente(Font.PLAIN, 13f));
            g2.setColor(Tema.TEXTO_SECUNDARIO);
            fm = g2.getFontMetrics();
            g2.drawString(detalle, (getWidth() - fm.stringWidth(detalle)) / 2, y + 24);
            g2.dispose();
        }

        private final class Renderizador extends DefaultTableCellRenderer {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, valor, seleccionada, false, fila, col);
                int columnaModelo = convertColumnIndexToModel(col);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF0F1F4)), new EmptyBorder(0, 14, 0, 14)));
                setHorizontalAlignment(columnaModelo == COL_EDAD ? SwingConstants.CENTER : SwingConstants.LEADING);
                setFont(columnaModelo == COL_CLAVE ? Tema.fuente(Font.PLAIN, 13f) : t.getFont());
                Color fondo = Tema.SUPERFICIE;
                if (seleccionada) {
                    fondo = Tema.ACENTO_SUAVE;
                } else if (fila == filaResaltada) {
                    fondo = new Color(0xE9F7EE);
                } else if (fila == filaHover) {
                    fondo = Tema.FILA_HOVER;
                }
                setBackground(fondo);
                setForeground(columnaModelo == COL_CLAVE && !seleccionada ? Tema.TEXTO_SECUNDARIO : Tema.TEXTO);
                return this;
            }
        }
    }

    /** Ejecuta una acción ante cualquier cambio de texto. */
    private static final class CambioDocumento implements javax.swing.event.DocumentListener {
        private final Runnable accion;

        CambioDocumento(Runnable accion) {
            this.accion = accion;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            accion.run();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            accion.run();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            accion.run();
        }
    }
}
