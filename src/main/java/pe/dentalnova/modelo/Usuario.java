package pe.dentalnova.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Usuario del sistema: PACIENTE (usa su celular) o ADMIN (usa nombre de usuario). */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROL_PACIENTE = "PACIENTE";
    public static final String ROL_ADMIN = "ADMIN";
    public static final String ACTIVO = "ACTIVO";
    public static final String INACTIVO = "INACTIVO";

    private int id;
    private String nombre;
    private String telefono;
    private String nombreUsuario;
    private String passwordHash;
    private String rol;
    private String estado;
    private LocalDateTime fechaRegistro;
    private int totalReservas; // solo para mostrar en el listado del administrador

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public int getTotalReservas() { return totalReservas; }
    public void setTotalReservas(int totalReservas) { this.totalReservas = totalReservas; }

    public boolean isAdmin() { return ROL_ADMIN.equals(rol); }
    public boolean isActivo() { return ACTIVO.equals(estado); }

    /** Fecha de registro con formato dd/MM/yyyy HH:mm para las JSP. */
    public String getFechaRegistroTexto() {
        return fechaRegistro == null ? "" : fechaRegistro.format(Formatos.FECHA_HORA);
    }
}
