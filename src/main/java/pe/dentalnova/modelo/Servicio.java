package pe.dentalnova.modelo;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Servicio odontológico del catálogo. */
public class Servicio {

    private int id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private boolean precioDesde; // true = se muestra "Desde S/ ..."
    private String imagen;       // nombre base de la foto, sin extensión
    private boolean activo;
    private int totalReservas;   // usado en el listado del administrador

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public boolean isPrecioDesde() { return precioDesde; }
    public void setPrecioDesde(boolean precioDesde) { this.precioDesde = precioDesde; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public int getTotalReservas() { return totalReservas; }
    public void setTotalReservas(int totalReservas) { this.totalReservas = totalReservas; }

    /** Precio con formato peruano: "S/ 1,500.00" o "Desde S/ 1,500.00". */
    public String getPrecioTexto() {
        if (precio == null) {
            return "";
        }
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        String texto = "S/ " + formato.format(precio);
        return precioDesde ? "Desde " + texto : texto;
    }
}
