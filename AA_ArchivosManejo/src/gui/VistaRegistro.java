package Ejemplo1.AA_ArchivosManejo.src.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

@SuppressWarnings("serial")
public class VistaRegistro extends JFrame {

    private JPanel contentPane;
    private JTextField txtClave;
    private JTextField txtNombre;
    private JTextField txtEdad;
    private JTextField txtApellido;

    /**
     * Create the frame.
     */
    public VistaRegistro() {
    	setIconImage(Toolkit.getDefaultToolkit().getImage(VistaRegistro.class.getResource("/imagenes/icono.jpg")));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 516, 325);
        setTitle("Registro de datos");

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(new BorderLayout(0, 0));

        JPanel panelCampos = new JPanel();
        panelCampos.setBackground(new Color(0, 255, 255));
        contentPane.add(panelCampos, BorderLayout.CENTER);
        panelCampos.setLayout(null);

        JLabel lblClave = new JLabel("Clave:");
        lblClave.setBounds(31, 126, 51, 14);
        panelCampos.add(lblClave);

        txtClave = new JTextField();
        txtClave.setBounds(110, 123, 51, 20);
        panelCampos.add(txtClave);
        txtClave.setColumns(5);

        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setBounds(31, 72, 64, 14);
        panelCampos.add(lblNombre);

        txtNombre = new JTextField();
        txtNombre.setBounds(110, 63, 147, 20);
        panelCampos.add(txtNombre);
        txtNombre.setColumns(10);
        
        JLabel lblApellido = new JLabel("Apellido");
        lblApellido.setBounds(31, 97, 49, 14);
        panelCampos.add(lblApellido);
        
        txtApellido = new JTextField();
        txtApellido.setBounds(110, 94, 147, 20);
        panelCampos.add(txtApellido);
        txtApellido.setColumns(10);

        JLabel lblEdad = new JLabel("Edad:");
        lblEdad.setBounds(31, 151, 37, 14);
        panelCampos.add(lblEdad);

        txtEdad = new JTextField();
        txtEdad.setBounds(110, 148, 37, 20);
        panelCampos.add(txtEdad);
        txtEdad.setColumns(5);

        // Crear bot�n "Guardar"
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(110, 209, 101, 23);
        panelCampos.add(btnGuardar);
        
      // Crear bot�n "Mostrar"
     // Crear JTextArea y JScrollPane
        JButton btnMostrar = new JButton("Mostrar");
        btnMostrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                DataInputStream archivo = null;

                // Crear StringBuilder para almacenar el resultado
                StringBuilder resultado = new StringBuilder();

                //creando e inicializando los campos del registro
                //observar que se debe usar clases apropiadas

                int clave=0;
                String nombre=new String("");
                String apellido=new String("");
                int edad=0;

                try{

                    //* abriendo archivo para lectura */

                    archivo = new DataInputStream( new FileInputStream("c:\\Temporal\\archivo7.txt") );

                    //leyendo archivo

                    resultado.append("ESTE ES EL ARCHIVO\n");
                    while (true)
                    {
                        clave=archivo.readInt();
                        resultado.append("CLAVE: "+clave+"\n");
                        nombre=archivo.readUTF();
                        resultado.append("NOMBRE: "+nombre+"\n");
                        apellido=archivo.readUTF();
                        resultado.append("APELLIDO: "+apellido+"\n");
                        edad=archivo.readInt();
                        resultado.append("EDAD: "+edad+"\n");
                        resultado.append("\n");
                    }
                }

                catch(FileNotFoundException fnfe) { /* Archivo no encontrado */ }
                catch (IOException ioe) { /* Error al escribir */ }

                // Crear JTextArea y JScrollPane
                JTextArea txtResultado = new JTextArea(resultado.toString());
                JScrollPane scrollResultado = new JScrollPane(txtResultado);
                scrollResultado.setBounds(10, 10, 400, 120);

                // Crear un nuevo JFrame para mostrar el JTextArea
                JFrame resultadoFrame = new JFrame("Resultado");
                resultadoFrame.getContentPane().add(scrollResultado);
                resultadoFrame.pack();
                resultadoFrame.setLocationRelativeTo(null); // centrar la ventana
                resultadoFrame.setSize(500, 400); // establecer tama�o
                resultadoFrame.setVisible(true);
            }
        });
        btnMostrar.setBounds(273, 209, 89, 23);
        panelCampos.add(btnMostrar);
        
        JLabel lblImagen = new JLabel("");
        lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
        lblImagen.setIcon(new ImageIcon(VistaRegistro.class.getResource("/imagenes/estudiante.png")));
        lblImagen.setBounds(327, 24, 132, 174);
        panelCampos.add(lblImagen);
        
        JLabel lblTitulo = new JLabel("Manejo de Archivos");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTitulo.setBounds(120, 24, 242, 14);
        panelCampos.add(lblTitulo);
        
        JButton btnSalir = new JButton("Salir");
        btnSalir.setForeground(new Color(255, 255, 255));
        btnSalir.setBackground(new Color(0, 128, 0));
        btnSalir.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		System.exit(0);
        	}
        });
        btnSalir.setBounds(190, 243, 89, 23);
        panelCampos.add(btnSalir);

        // Configurar acci�n al presionar el bot�n "Guardar"
        btnGuardar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Obtener valores de los campos
            	
				    int clave = Integer.parseInt(txtClave.getText());
				    String nombre = txtNombre.getText();
				    String apellido = txtApellido.getText();
                   	int edad = Integer.parseInt(txtEdad.getText());
                
                // Escribir los valores en el archivo
                
                try {
                    DataOutputStream archivo = new DataOutputStream(new FileOutputStream("c:\\Temporal\\archivo7.txt", true));
                    archivo.writeInt(clave);
                    archivo.writeUTF(nombre);
                    archivo.writeUTF(apellido);
                    archivo.writeInt(edad);;
                    archivo.close();
                    JOptionPane.showMessageDialog(null, "USTED ACABA DE INGRESAR UN REGISTRO");
                } catch (IOException ex) {
                    ex.printStackTrace();
                } 
               }
           
        });

    }
}
