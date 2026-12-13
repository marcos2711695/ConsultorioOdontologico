package pe.dentalnova.util;

/** Error de una regla del negocio con un mensaje comprensible para el usuario. */
public class NegocioException extends Exception {
    private static final long serialVersionUID = 1L;

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
