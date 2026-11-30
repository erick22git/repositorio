import java.io.Serializable;

public class Cobro implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean aprobado;
    private String codigoTransaccion;
    private String motivo;
    private double saldoRestante;

    public Cobro(boolean aprobado, String codigoTransaccion, String motivo, double saldoRestante) {
        this.aprobado = aprobado;
        this.codigoTransaccion = codigoTransaccion;
        this.motivo = motivo;
        this.saldoRestante = saldoRestante;
    }

    public boolean isAprobado() { return aprobado; }
    public String getCodigoTransaccion() { return codigoTransaccion; }
    public String getMotivo() { return motivo; }
    public double getSaldoRestante() { return saldoRestante; }

    @Override
    public String toString() {
        return aprobado ? "Cobro aprobado " + codigoTransaccion + ", saldo Bs " + saldoRestante : "Cobro rechazado: " + motivo;
    }
}
