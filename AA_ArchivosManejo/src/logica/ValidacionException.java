package logica;

/**
 * Error de validación asociado a un campo concreto del formulario.
 */
public class ValidacionException extends IllegalArgumentException {

    public enum Campo { CLAVE, NOMBRE, APELLIDO, EDAD }

    private final Campo campo;

    public ValidacionException(Campo campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public Campo getCampo() {
        return campo;
    }
}
