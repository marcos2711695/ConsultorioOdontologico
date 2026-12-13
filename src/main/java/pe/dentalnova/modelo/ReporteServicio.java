package pe.dentalnova.modelo;

/** Fila del reporte "Servicios más solicitados". */
public class ReporteServicio {

    private String nombreServicio;
    private int totalSolicitudes; // reservas PENDIENTE + CONFIRMADA
    private int totalCanceladas;  // se muestran aparte, no cuentan en el ranking

    public ReporteServicio(String nombreServicio, int totalSolicitudes, int totalCanceladas) {
        this.nombreServicio = nombreServicio;
        this.totalSolicitudes = totalSolicitudes;
        this.totalCanceladas = totalCanceladas;
    }

    public String getNombreServicio() { return nombreServicio; }
    public int getTotalSolicitudes() { return totalSolicitudes; }
    public int getTotalCanceladas() { return totalCanceladas; }
}
