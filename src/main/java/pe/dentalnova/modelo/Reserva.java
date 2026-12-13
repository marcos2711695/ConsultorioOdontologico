package pe.dentalnova.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Reserva (solicitud de cita) de un paciente para un servicio. */
public class Reserva {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String CANCELADA = "CANCELADA";

    private int id;
    private int usuarioId;
    private int servicioId;
    private LocalDate fecha;
    private LocalTime hora;
    private String estado;
    private String observacion;
    private LocalDateTime fechaCreacion;
    // Datos de las tablas relacionadas (JOIN) para mostrar en pantalla
    private String nombrePaciente;
    private String telefonoPaciente;
    private String nombreServicio;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public int getServicioId() { return servicioId; }
    public void setServicioId(int servicioId) { this.servicioId = servicioId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public String getNombrePaciente() { return nombrePaciente; }
    public void setNombrePaciente(String nombrePaciente) { this.nombrePaciente = nombrePaciente; }
    public String getTelefonoPaciente() { return telefonoPaciente; }
    public void setTelefonoPaciente(String telefonoPaciente) { this.telefonoPaciente = telefonoPaciente; }
    public String getNombreServicio() { return nombreServicio; }
    public void setNombreServicio(String nombreServicio) { this.nombreServicio = nombreServicio; }

    // Textos con formato para las JSP
    public String getFechaTexto() { return fecha == null ? "" : fecha.format(Formatos.FECHA); }
    public String getHoraTexto() { return hora == null ? "" : hora.format(Formatos.HORA); }
    public String getFechaCreacionTexto() {
        return fechaCreacion == null ? "" : fechaCreacion.format(Formatos.FECHA_HORA);
    }
    /** Fecha en formato ISO (yyyy-MM-dd) para precargar un input type="date". */
    public String getFechaIso() { return fecha == null ? "" : fecha.toString(); }
}
