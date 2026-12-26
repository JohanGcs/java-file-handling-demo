package logica;

/**
 * Datos de una persona registrada.
 */
public class Registro {
    private int clave;
    private String nombre;
    private String apellido;
    private int edad;

    public Registro(int clave, String nombre, String apellido, int edad) {
        this.clave = clave;
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
    }

    public int getClave() {
        return clave;
    }

    public void setClave(int clave) {
        this.clave = clave;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    @Override
    public String toString() {
        return "Registro{clave=" + clave + ", nombre='" + nombre + "', apellido='" + apellido + "', edad=" + edad + "}";
    }
}
