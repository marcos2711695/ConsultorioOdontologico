package pe.dentalnova.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import pe.dentalnova.modelo.Reserva;
import pe.dentalnova.util.ConexionDB;
import pe.dentalnova.util.NegocioException;

/** Acceso a datos de la tabla reservas (patrón DAO). */
public class ReservaDAO {

    private static final String SELECT_BASE =
            "SELECT r.*, u.nombre AS nombre_paciente, u.telefono AS telefono_paciente, s.nombre AS nombre_servicio "
          + "FROM reservas r "
          + "JOIN usuarios u ON u.id = r.usuario_id "
          + "JOIN servicios s ON s.id = r.servicio_id ";

    // =====================================================================
    // CASO DE USO TRANSACCIONAL: registrar una reserva de cita
    // =====================================================================
    /**
     * Registra la reserva dentro de una transacción JDBC:
     * 1) verifica que el servicio exista y esté activo,
     * 2) verifica que la fecha/hora no esté ocupada por otra reserva activa,
     * 3) inserta la reserva con estado PENDIENTE y hace commit().
     * Si algo falla se ejecuta rollback() y no se guarda nada.
     */
    public int registrarReserva(Reserva reserva) throws SQLException, NegocioException {
        Connection cn = null;
        try {
            cn = ConexionDB.getConexion();
            cn.setAutoCommit(false); // inicio de la transacción

            // 1) El servicio debe estar activo (FOR UPDATE bloquea la fila hasta el commit)
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT activo FROM servicios WHERE id = ? FOR UPDATE")) {
                ps.setInt(1, reserva.getServicioId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("activo")) {
                        throw new NegocioException("El servicio seleccionado no está disponible.");
                    }
                }
            }

            // 2) El horario no debe estar ocupado por una reserva PENDIENTE o CONFIRMADA
            if (horarioOcupado(cn, reserva.getFecha(), reserva.getHora(), 0)) {
                throw new NegocioException("El horario " + reserva.getHoraTexto() + " del "
                        + reserva.getFechaTexto() + " ya está reservado. Por favor elija otro.");
            }

            // 3) Insertar la reserva
            int idGenerado;
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO reservas (usuario_id, servicio_id, fecha, hora, estado, observacion) "
                  + "VALUES (?, ?, ?, ?, 'PENDIENTE', ?)", PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, reserva.getUsuarioId());
                ps.setInt(2, reserva.getServicioId());
                ps.setDate(3, Date.valueOf(reserva.getFecha()));
                ps.setTime(4, Time.valueOf(reserva.getHora()));
                ps.setString(5, reserva.getObservacion());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    idGenerado = rs.next() ? rs.getInt(1) : 0;
                }
            }

            cn.commit(); // todo correcto: se confirman los cambios
            return idGenerado;

        } catch (SQLException | NegocioException | RuntimeException e) {
            deshacer(cn); // cualquier error: rollback
            throw e;
        } finally {
            cerrar(cn);
        }
    }

    /** Modificación de una reserva por el administrador (también en transacción). */
    public void actualizarReserva(int id, int servicioId, LocalDate fecha, LocalTime hora, String estado)
            throws SQLException, NegocioException {
        Connection cn = null;
        try {
            cn = ConexionDB.getConexion();
            cn.setAutoCommit(false);
            // Si la reserva seguirá activa, el nuevo horario no debe chocar con otra reserva activa
            if (!Reserva.CANCELADA.equals(estado) && horarioOcupado(cn, fecha, hora, id)) {
                throw new NegocioException("Ese horario ya está ocupado por otra reserva activa.");
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE reservas SET servicio_id = ?, fecha = ?, hora = ?, estado = ? WHERE id = ?")) {
                ps.setInt(1, servicioId);
                ps.setDate(2, Date.valueOf(fecha));
                ps.setTime(3, Time.valueOf(hora));
                ps.setString(4, estado);
                ps.setInt(5, id);
                if (ps.executeUpdate() != 1) {
                    throw new NegocioException("La reserva no existe.");
                }
            }
            cn.commit();
        } catch (SQLException | NegocioException | RuntimeException e) {
            deshacer(cn);
            throw e;
        } finally {
            cerrar(cn);
        }
    }

    /** Cambio rápido de estado (confirmar / cancelar). Cancelar = eliminación lógica. */
    public void cambiarEstado(int id, String nuevoEstado) throws SQLException, NegocioException {
        Reserva r = buscarPorId(id);
        if (r == null) {
            throw new NegocioException("La reserva no existe.");
        }
        actualizarReserva(id, r.getServicioId(), r.getFecha(), r.getHora(), nuevoEstado);
    }

    // ===================================================================== consultas

    /** Consulta del paciente: SOLO sus propias reservas (el id sale de la sesión). */
    public List<Reserva> listarPorUsuario(int usuarioId) throws SQLException {
        String sql = SELECT_BASE + "WHERE r.usuario_id = ? ORDER BY r.fecha DESC, r.hora DESC";
        List<Reserva> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            llenarLista(ps, lista);
        }
        return lista;
    }

    /** Consulta del administrador: todas las reservas, con filtro opcional por fecha y estado. */
    public List<Reserva> listarTodas(LocalDate fecha, String estado) throws SQLException {
        String sql = SELECT_BASE
                   + "WHERE (? IS NULL OR r.fecha = ?) AND (? = '' OR r.estado = ?) "
                   + "ORDER BY r.fecha DESC, r.hora DESC";
        String est = estado == null ? "" : estado;
        List<Reserva> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            Date f = fecha == null ? null : Date.valueOf(fecha);
            ps.setDate(1, f);
            ps.setDate(2, f);
            ps.setString(3, est);
            ps.setString(4, est);
            llenarLista(ps, lista);
        }
        return lista;
    }

    /** Reporte A: reservas entre dos fechas (incluidas). */
    public List<Reserva> listarPorPeriodo(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = SELECT_BASE + "WHERE r.fecha BETWEEN ? AND ? ORDER BY r.fecha, r.hora";
        List<Reserva> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            llenarLista(ps, lista);
        }
        return lista;
    }

    public Reserva buscarPorId(int id) throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + "WHERE r.id = ?")) {
            ps.setInt(1, id);
            llenarLista(ps, lista);
        }
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Horas ocupadas (reservas activas) de un día; usado por la consulta AJAX de disponibilidad. */
    public List<LocalTime> horasOcupadas(LocalDate fecha) throws SQLException {
        String sql = "SELECT hora FROM reservas WHERE fecha = ? AND estado IN ('PENDIENTE','CONFIRMADA')";
        List<LocalTime> horas = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    horas.add(rs.getTime("hora").toLocalTime());
                }
            }
        }
        return horas;
    }

    // ===================================================================== privados

    /** true si ya existe otra reserva activa en esa fecha y hora (excluye idExcluido). */
    private boolean horarioOcupado(Connection cn, LocalDate fecha, LocalTime hora, int idExcluido) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservas WHERE fecha = ? AND hora = ? "
                   + "AND estado IN ('PENDIENTE','CONFIRMADA') AND id <> ? FOR UPDATE";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setTime(2, Time.valueOf(hora));
            ps.setInt(3, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void llenarLista(PreparedStatement ps, List<Reserva> lista) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Reserva r = new Reserva();
                r.setId(rs.getInt("id"));
                r.setUsuarioId(rs.getInt("usuario_id"));
                r.setServicioId(rs.getInt("servicio_id"));
                r.setFecha(rs.getDate("fecha").toLocalDate());
                r.setHora(rs.getTime("hora").toLocalTime());
                r.setEstado(rs.getString("estado"));
                r.setObservacion(rs.getString("observacion"));
                Timestamp ts = rs.getTimestamp("fecha_creacion");
                r.setFechaCreacion(ts == null ? null : ts.toLocalDateTime());
                r.setNombrePaciente(rs.getString("nombre_paciente"));
                r.setTelefonoPaciente(rs.getString("telefono_paciente"));
                r.setNombreServicio(rs.getString("nombre_servicio"));
                lista.add(r);
            }
        }
    }

    private void deshacer(Connection cn) {
        if (cn != null) {
            try {
                cn.rollback();
            } catch (SQLException ignorada) {
                // la conexión pudo cerrarse; no hay nada más que deshacer
            }
        }
    }

    private void cerrar(Connection cn) {
        if (cn != null) {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException ignorada) {
                // liberar recursos sin ocultar el error original
            }
        }
    }
}
