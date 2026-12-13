package pe.dentalnova.modelo;

import java.time.format.DateTimeFormatter;

/** Formatos de fecha y hora usados para mostrar datos en pantalla. */
public final class Formatos {
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatos() { }
}
