package logica;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import logica.ValidacionException.Campo;
import persistencia.Archivo;

/**
 * Mantiene los registros en memoria, valida los datos y guarda cada cambio en el archivo.
 * Si la escritura falla, el cambio en memoria se revierte para no perder la coherencia.
 */
public class GestorRegistros {

    public static final int LONGITUD_MAXIMA_TEXTO = 40;
    public static final int EDAD_MAXIMA = 130;

    private final List<Registro> registros = new ArrayList<>();
    private Path archivo;

    public Path getArchivo() {
        return archivo;
    }

    public List<Registro> getRegistros() {
        return Collections.unmodifiableList(registros);
    }

    /** Carga el archivo indicado. Si no existe, se empieza con una lista vacía y se creará al guardar. */
    public void cargar(Path ruta) throws IOException {
        List<Registro> leidos = Archivo.leer(ruta);
        registros.clear();
        registros.addAll(leidos);
        archivo = ruta;
    }

    public Registro agregar(int clave, String nombre, String apellido, int edad) throws IOException {
        exigirArchivo();
        validarClave(clave);
        if (buscar(clave).isPresent()) {
            throw new ValidacionException(Campo.CLAVE, "Ya existe un registro con la clave " + clave + ".");
        }
        Registro nuevo = new Registro(clave,
                validarTexto(nombre, Campo.NOMBRE, "El nombre"),
                validarTexto(apellido, Campo.APELLIDO, "El apellido"),
                validarEdad(edad));
        registros.add(nuevo);
        try {
            persistir();
        } catch (IOException e) {
            registros.remove(registros.size() - 1);
            throw e;
        }
        return nuevo;
    }

    public void actualizar(int clave, String nombre, String apellido, int edad) throws IOException {
        exigirArchivo();
        Registro registro = buscar(clave).orElseThrow(
                () -> new ValidacionException(Campo.CLAVE, "No existe un registro con la clave " + clave + "."));
        String nuevoNombre = validarTexto(nombre, Campo.NOMBRE, "El nombre");
        String nuevoApellido = validarTexto(apellido, Campo.APELLIDO, "El apellido");
        int nuevaEdad = validarEdad(edad);

        String nombreAnterior = registro.getNombre();
        String apellidoAnterior = registro.getApellido();
        int edadAnterior = registro.getEdad();

        registro.setNombre(nuevoNombre);
        registro.setApellido(nuevoApellido);
        registro.setEdad(nuevaEdad);
        try {
            persistir();
        } catch (IOException e) {
            registro.setNombre(nombreAnterior);
            registro.setApellido(apellidoAnterior);
            registro.setEdad(edadAnterior);
            throw e;
        }
    }

    public void eliminar(int clave) throws IOException {
        exigirArchivo();
        int indice = indiceDe(clave);
        if (indice < 0) {
            throw new ValidacionException(Campo.CLAVE, "No existe un registro con la clave " + clave + ".");
        }
        Registro eliminado = registros.remove(indice);
        try {
            persistir();
        } catch (IOException e) {
            registros.add(indice, eliminado);
            throw e;
        }
    }

    public Optional<Registro> buscar(int clave) {
        int indice = indiceDe(clave);
        return indice < 0 ? Optional.empty() : Optional.of(registros.get(indice));
    }

    public double edadPromedio() {
        return registros.stream().mapToInt(Registro::getEdad).average().orElse(0);
    }

    private int indiceDe(int clave) {
        for (int i = 0; i < registros.size(); i++) {
            if (registros.get(i).getClave() == clave) {
                return i;
            }
        }
        return -1;
    }

    private void persistir() throws IOException {
        Archivo.guardar(archivo, registros);
    }

    private void exigirArchivo() {
        if (archivo == null) {
            throw new IllegalStateException("No hay ningún archivo abierto.");
        }
    }

    private static void validarClave(int clave) {
        if (clave <= 0) {
            throw new ValidacionException(Campo.CLAVE, "La clave debe ser un número mayor que 0.");
        }
    }

    private static int validarEdad(int edad) {
        if (edad < 0 || edad > EDAD_MAXIMA) {
            throw new ValidacionException(Campo.EDAD, "La edad debe estar entre 0 y " + EDAD_MAXIMA + ".");
        }
        return edad;
    }

    private static String validarTexto(String texto, Campo campo, String etiqueta) {
        String limpio = texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            throw new ValidacionException(campo, etiqueta + " es obligatorio.");
        }
        if (limpio.length() > LONGITUD_MAXIMA_TEXTO) {
            throw new ValidacionException(campo, etiqueta + " admite como máximo " + LONGITUD_MAXIMA_TEXTO + " caracteres.");
        }
        if (!limpio.matches("[\\p{L} .'-]+")) {
            throw new ValidacionException(campo, etiqueta + " solo puede contener letras.");
        }
        return limpio;
    }
}
