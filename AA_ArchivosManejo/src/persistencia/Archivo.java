package Ejemplo1.AA_ArchivosManejo.src.persistencia;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import logica.Registro;

public class Archivo {
    private DataOutputStream archivo = null;
    private DataInputStream entrada = null;

    public void abrir(String nombreArchivo) throws FileNotFoundException {
        archivo = new DataOutputStream(new FileOutputStream(nombreArchivo, true));
        entrada = new DataInputStream(new FileInputStream(nombreArchivo));
    }

    public void cerrar() throws IOException {
        if (archivo != null) {
            archivo.close();
        }
        if (entrada != null) {
            entrada.close();
        }
    }

    public void escribir(Registro registro) throws IOException {
        archivo.writeInt(registro.getClave());
        archivo.writeUTF(registro.getNombre());
        archivo.writeUTF(registro.getApellido());
        archivo.writeInt(registro.getEdad());
    }

    public List<Registro> leer() throws IOException {
        List<Registro> registros = new ArrayList<>();
        while (entrada.available() > 0) {
            int clave = entrada.readInt();
            String nombre = entrada.readUTF();
            String apellido = entrada.readUTF();
            int edad = entrada.readInt();
            registros.add(new Registro(clave, nombre, apellido, edad));
        }
        return registros;
    }
}

