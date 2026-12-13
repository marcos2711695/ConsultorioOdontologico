package pe.dentalnova.modelo;

public class ReporteServicio {

    private String nombreServicio;
    private int totalSolicitudes;
    private int totalCanceladas;

    public ReporteServicio(String nombreServicio, int totalSolicitudes, int totalCanceladas) {
        this.nombreServicio = nombreServicio;
        this.totalSolicitudes = totalSolicitudes;
        this.totalCanceladas = totalCanceladas;
    }

    public String getNombreServicio() { return nombreServicio; }
    public int getTotalSolicitudes() { return totalSolicitudes; }
    public int getTotalCanceladas() { return totalCanceladas; }
}
