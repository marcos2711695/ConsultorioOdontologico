package pe.dentalnova.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import pe.dentalnova.modelo.Usuario;
import pe.dentalnova.util.ConexionDB;

/** Acceso a datos de la tabla usuarios (patrón DAO). */
public class UsuarioDAO {

    private static final String COLUMNAS =
            "u.id, u.nombre, u.telefono, u.nombre_usuario, u.password_hash, u.rol, u.estado, u.fecha_registro";

    /** Inserta un usuario y devuelve el id generado. */
    public int insertar(Usuario u) throws SQLException {
        // Validación en Java: PACIENTE requiere teléfono; ADMIN requiere nombre de usuario
        if (Usuario.ROL_PACIENTE.equals(u.getRol()) && (u.getTelefono() == null || u.getTelefono().isEmpty())) {
            throw new IllegalArgumentException("Un PACIENTE debe tener teléfono");
        }
        if (Usuario.ROL_ADMIN.equals(u.getRol()) && (u.getNombreUsuario() == null || u.getNombreUsuario().isEmpty())) {
            throw new IllegalArgumentException("Un ADMIN debe tener nombre de usuario");
        }
        String sql = "INSERT INTO usuarios (nombre, telefono, nombre_usuario, password_hash, rol, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getTelefono());
            ps.setString(3, u.getNombreUsuario());
            ps.setString(4, u.getPasswordHash());
            ps.setString(5, u.getRol());
            ps.setString(6, u.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Login del paciente: busca por celular (solo rol PACIENTE). */
    public Usuario buscarPacientePorTelefono(String telefono) throws SQLException {
        return buscarUno("SELECT " + COLUMNAS + " FROM usuarios u WHERE u.telefono = ? AND u.rol = 'PACIENTE'", telefono);
    }

    /** Login del doctor: busca por nombre de usuario (solo rol ADMIN). */
    public Usuario buscarPorNombreUsuario(String nombreUsuario) throws SQLException {
        return buscarUno("SELECT " + COLUMNAS + " FROM usuarios u WHERE u.nombre_usuario = ? AND u.rol = 'ADMIN'", nombreUsuario);
    }

    public Usuario buscarPorId(int id) throws SQLException {
        return buscarUno("SELECT " + COLUMNAS + " FROM usuarios u WHERE u.id = ?", id);
    }

    public boolean existeAlgunAdmin() throws SQLException {
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM usuarios WHERE rol = 'ADMIN'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Indica si el celular ya está registrado por otro usuario distinto de idExcluido. */
    public boolean existeTelefono(String telefono, int idExcluido) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE telefono = ? AND id <> ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, telefono);
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Lista de pacientes con su cantidad de reservas; filtro opcional por nombre o celular. */
    public List<Usuario> listarPacientes(String texto) throws SQLException {
        String sql = "SELECT " + COLUMNAS + ", COUNT(r.id) AS total_reservas FROM usuarios u "
                   + "LEFT JOIN reservas r ON r.usuario_id = u.id "
                   + "WHERE u.rol = 'PACIENTE' AND (? = '' OR u.nombre LIKE ? OR u.telefono LIKE ?) "
                   + "GROUP BY u.id ORDER BY u.nombre";
        String filtro = texto == null ? "" : texto.trim();
        List<Usuario> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, "%" + filtro + "%");
            ps.setString(3, "%" + filtro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = mapear(rs);
                    u.setTotalReservas(rs.getInt("total_reservas"));
                    lista.add(u);
                }
            }
        }
        return lista;
    }

    /** El administrador modifica nombre y celular de un paciente (nunca su rol). */
    public boolean actualizarPaciente(int id, String nombre, String telefono) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ?, telefono = ? WHERE id = ? AND rol = 'PACIENTE'";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, telefono);
            ps.setInt(3, id);
            return ps.executeUpdate() == 1;
        }
    }

    /** Activar / desactivar (eliminación lógica) la cuenta de un paciente. */
    public boolean cambiarEstadoPaciente(int id, String estado) throws SQLException {
        String sql = "UPDATE usuarios SET estado = ? WHERE id = ? AND rol = 'PACIENTE'";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    // ----------------------------------------------------------------- privados

    private Usuario buscarUno(String sql, Object parametro) throws SQLException {
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setTelefono(rs.getString("telefono"));
        u.setNombreUsuario(rs.getString("nombre_usuario"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(rs.getString("rol"));
        u.setEstado(rs.getString("estado"));
        Timestamp ts = rs.getTimestamp("fecha_registro");
        u.setFechaRegistro(ts == null ? null : ts.toLocalDateTime());
        return u;
    }
}
