package pe.dentalnova.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import pe.dentalnova.modelo.Servicio;
import pe.dentalnova.util.ConexionDB;

public class ServicioDAO {

    public List<Servicio> listarActivos() throws SQLException {
        return listar("SELECT s.*, 0 AS total_reservas FROM servicios s WHERE s.activo = 1 ORDER BY s.nombre");
    }

    public List<Servicio> listarTodos() throws SQLException {
        return listar("SELECT s.*, COUNT(r.id) AS total_reservas FROM servicios s "
                    + "LEFT JOIN reservas r ON r.servicio_id = s.id GROUP BY s.id ORDER BY s.nombre");
    }

    public Servicio buscarPorId(int id) throws SQLException {
        String sql = "SELECT s.*, (SELECT COUNT(*) FROM reservas r WHERE r.servicio_id = s.id) AS total_reservas "
                   + "FROM servicios s WHERE s.id = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean existeNombre(String nombre, int idExcluido) throws SQLException {
        String sql = "SELECT COUNT(*) FROM servicios WHERE nombre = ? AND id <> ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Servicio s) throws SQLException {
        String sql = "INSERT INTO servicios (nombre, descripcion, precio, precio_desde, imagen, activo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getDescripcion());
            ps.setBigDecimal(3, s.getPrecio());
            ps.setBoolean(4, s.isPrecioDesde());
            ps.setString(5, s.getImagen());
            ps.setBoolean(6, s.isActivo());
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Servicio s) throws SQLException {
        String sql = "UPDATE servicios SET nombre = ?, descripcion = ?, precio = ?, precio_desde = ?, imagen = ?, activo = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getDescripcion());
            ps.setBigDecimal(3, s.getPrecio());
            ps.setBoolean(4, s.isPrecioDesde());
            ps.setString(5, s.getImagen());
            ps.setBoolean(6, s.isActivo());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean cambiarActivo(int id, boolean activo) throws SQLException {
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement("UPDATE servicios SET activo = ? WHERE id = ?")) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminarSinReservas(int id) throws SQLException {
        String sql = "DELETE FROM servicios WHERE id = ? AND NOT EXISTS (SELECT 1 FROM reservas r WHERE r.servicio_id = ?)";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Servicio> listar(String sql) throws SQLException {
        List<Servicio> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Servicio mapear(ResultSet rs) throws SQLException {
        Servicio s = new Servicio();
        s.setId(rs.getInt("id"));
        s.setNombre(rs.getString("nombre"));
        s.setDescripcion(rs.getString("descripcion"));
        s.setPrecio(rs.getBigDecimal("precio"));
        s.setPrecioDesde(rs.getBoolean("precio_desde"));
        s.setImagen(rs.getString("imagen"));
        s.setActivo(rs.getBoolean("activo"));
        s.setTotalReservas(rs.getInt("total_reservas"));
        return s;
    }
}
