package persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import logica.Registro;

/**
 * Lectura y escritura de registros en un archivo binario.
 * Formato de cada registro (igual al de la versión original): int clave, UTF nombre, UTF apellido, int edad.
 */
public final class Archivo {

    private Archivo() {
    }

    public static List<Registro> leer(Path ruta) throws IOException {
        List<Registro> registros = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return registros;
        }
        try (DataInputStream entrada = new DataInputStream(new BufferedInputStream(Files.newInputStream(ruta)))) {
            while (true) {
                int clave;
                try {
                    clave = entrada.readInt();
                } catch (EOFException finDeArchivo) {
                    break;
                }
                try {
                    String nombre = entrada.readUTF();
                    String apellido = entrada.readUTF();
                    int edad = entrada.readInt();
                    registros.add(new Registro(clave, nombre, apellido, edad));
                } catch (EOFException e) {
                    throw new IOException("El archivo está incompleto o dañado (registro " + (registros.size() + 1) + ").", e);
                }
            }
        }
        return registros;
    }

    /**
     * Reescribe el archivo completo. Se escribe primero en un archivo temporal y luego se reemplaza,
     * así un fallo a mitad de la escritura no deja el archivo original corrupto.
     */
    public static void guardar(Path ruta, List<Registro> registros) throws IOException {
        Path destino = ruta.toAbsolutePath();
        Path carpeta = destino.getParent();
        Files.createDirectories(carpeta);
        Path temporal = Files.createTempFile(carpeta, "registros", ".tmp");
        try {
            try (DataOutputStream salida = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temporal)))) {
                for (Registro registro : registros) {
                    salida.writeInt(registro.getClave());
                    salida.writeUTF(registro.getNombre());
                    salida.writeUTF(registro.getApellido());
                    salida.writeInt(registro.getEdad());
                }
            }
            try {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /** Exporta a CSV separado por ';' con BOM UTF-8 para que Excel lo abra bien con configuración en español. */
    public static void exportarCsv(Path ruta, List<Registro> registros) throws IOException {
        try (BufferedWriter salida = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            salida.write('\uFEFF');
            salida.write("Clave;Nombre;Apellido;Edad");
            salida.newLine();
            for (Registro r : registros) {
                salida.write(r.getClave() + ";" + celdaCsv(r.getNombre()) + ";" + celdaCsv(r.getApellido()) + ";" + r.getEdad());
                salida.newLine();
            }
        }
    }

    private static String celdaCsv(String valor) {
        String texto = valor;
        // Evita que una hoja de cálculo interprete el texto como fórmula.
        if (!texto.isEmpty() && "=+-@".indexOf(texto.charAt(0)) >= 0) {
            texto = "'" + texto;
        }
        if (texto.contains(";") || texto.contains("\"") || texto.contains("\n")) {
            texto = "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
