import java.io.Serializable;

public class Pago implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean aprobado;
    private String codigoAutorizacion;
    private String motivo;

    public Pago(boolean aprobado, String codigoAutorizacion, String motivo) {
        this.aprobado = aprobado;
        this.codigoAutorizacion = codigoAutorizacion;
        this.motivo = motivo;
    }

    public boolean isAprobado() { return aprobado; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public String getMotivo() { return motivo; }

    @Override
    public String toString() {
        return aprobado ? "Pago aprobado " + codigoAutorizacion : "Pago rechazado: " + motivo;
    }
}
