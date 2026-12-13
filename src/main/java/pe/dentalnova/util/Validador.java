package pe.dentalnova.util;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class Validador {

    // l-v 9 a 19, sab 9 a 15, dom cerrado
    public static final int MINUTOS_POR_CITA = 30;

    private Validador() { }

    public static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean celularValido(String telefono) {
        return telefono != null && telefono.matches("9\\d{8}");
    }

    public static boolean nombreValido(String nombre) {
        return nombre != null && nombre.trim().length() >= 3 && nombre.trim().length() <= 100
                && nombre.trim().matches("[\\p{L} .'-]+");
    }

    public static boolean passwordValida(String password) {
        return password != null && password.length() >= 8 && password.length() <= 64
                && password.matches(".*[A-Za-z].*") && password.matches(".*\\d.*");
    }

    public static String limpiarCelular(String telefono) {
        return telefono == null ? null : telefono.replaceAll("[\\s-]", "");
    }

    public static LocalDate leerFecha(String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalTime leerHora(String texto) {
        try {
            return LocalTime.parse(texto);
        } catch (Exception e) {
            return null;
        }
    }

    public static Integer leerEntero(String texto) {
        try {
            return Integer.valueOf(texto.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static BigDecimal leerPrecio(String texto) {
        try {
            BigDecimal precio = new BigDecimal(texto.trim());
            return precio.signum() > 0 && precio.compareTo(new BigDecimal("99999")) <= 0 ? precio : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static List<LocalTime> horasDeAtencion(LocalDate fecha) {
        List<LocalTime> horas = new ArrayList<>();
        if (fecha == null || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return horas;
        }
        LocalTime cierre = fecha.getDayOfWeek() == DayOfWeek.SATURDAY ? LocalTime.of(15, 0) : LocalTime.of(19, 0);
        for (LocalTime h = LocalTime.of(9, 0); h.isBefore(cierre); h = h.plusMinutes(MINUTOS_POR_CITA)) {
            horas.add(h);
        }
        return horas;
    }

    public static String validarFechaHoraCita(LocalDate fecha, LocalTime hora) {
        if (fecha == null || hora == null) {
            return "Seleccione una fecha y una hora válidas.";
        }
        LocalDate hoy = LocalDate.now();
        if (fecha.isBefore(hoy)) {
            return "La fecha de la cita no puede ser anterior a hoy.";
        }
        if (fecha.isAfter(hoy.plusMonths(3))) {
            return "Solo se pueden solicitar citas con hasta 3 meses de anticipación.";
        }
        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return "Los domingos el consultorio permanece cerrado.";
        }
        if (!horasDeAtencion(fecha).contains(hora)) {
            return "La hora elegida está fuera del horario de atención.";
        }
        if (fecha.equals(hoy) && !hora.isAfter(LocalTime.now())) {
            return "La hora elegida ya pasó. Elija una hora posterior.";
        }
        return null;
    }
}
