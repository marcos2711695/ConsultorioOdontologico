package pe.dentalnova.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import pe.dentalnova.modelo.ReporteServicio;
import pe.dentalnova.util.ConexionDB;

/** Consultas de agregación para los dos reportes del administrador. */
public class ReporteDAO {

    /** Reporte A (totales): cantidad de reservas por estado dentro del periodo. */
    public Map<String, Integer> totalesPorEstado(LocalDate desde, LocalDate hasta) throws SQLException {
        Map<String, Integer> totales = new LinkedHashMap<>();
        totales.put("PENDIENTE", 0);
        totales.put("CONFIRMADA", 0);
        totales.put("CANCELADA", 0);
        String sql = "SELECT estado, COUNT(*) AS total FROM reservas WHERE fecha BETWEEN ? AND ? GROUP BY estado";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totales.put(rs.getString("estado"), rs.getInt("total"));
                }
            }
        }
        return totales;
    }

    /**
     * Reporte B: servicios más solicitados. Cuenta solo reservas PENDIENTE o CONFIRMADA
     * y muestra aparte las canceladas. Ordenado de mayor a menor.
     */
    public List<ReporteServicio> serviciosMasSolicitados() throws SQLException {
        String sql = "SELECT s.nombre, "
                   + "SUM(CASE WHEN r.estado IN ('PENDIENTE','CONFIRMADA') THEN 1 ELSE 0 END) AS solicitudes, "
                   + "SUM(CASE WHEN r.estado = 'CANCELADA' THEN 1 ELSE 0 END) AS canceladas "
                   + "FROM servicios s LEFT JOIN reservas r ON r.servicio_id = s.id "
                   + "GROUP BY s.id, s.nombre ORDER BY solicitudes DESC, s.nombre";
        List<ReporteServicio> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ReporteServicio(rs.getString("nombre"), rs.getInt("solicitudes"), rs.getInt("canceladas")));
            }
        }
        return lista;
    }
}
