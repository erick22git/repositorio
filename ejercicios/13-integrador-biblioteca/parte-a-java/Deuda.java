import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Deuda implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean ok;
    private final String mensaje;
    private final String ru;
    private final String nombre;
    private final double total;
    private final List<String> detalle;

    public Deuda(boolean ok, String mensaje, String ru, String nombre, double total, List<String> detalle) {
        this.ok = ok;
        this.mensaje = mensaje;
        this.ru = ru;
        this.nombre = nombre;
        this.total = total;
        this.detalle = new ArrayList<>(detalle);
    }

    public static Deuda error(String mensaje) {
        return new Deuda(false, mensaje, "", "", 0, new ArrayList<>());
    }

    public boolean isOk() { return ok; }
    public String getMensaje() { return mensaje; }
    public String getRu() { return ru; }
    public String getNombre() { return nombre; }
    public double getTotal() { return total; }
    public List<String> getDetalle() { return detalle; }

    @Override
    public String toString() {
        if (!ok) return "ERROR: " + mensaje;
        return mensaje + " | " + nombre + " (RU " + ru + ") debe Bs " + total + " " + detalle;
    }
}
