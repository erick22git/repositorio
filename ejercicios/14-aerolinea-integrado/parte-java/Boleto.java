import java.io.Serializable;

public class Boleto implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean confirmado;
    private String codigoReserva;
    private String pasajero;
    private String vuelo;
    private int asientos;
    private double montoBs;
    private String motivo;

    public Boleto(boolean confirmado, String codigoReserva, String pasajero, String vuelo, int asientos, double montoBs, String motivo) {
        this.confirmado = confirmado;
        this.codigoReserva = codigoReserva;
        this.pasajero = pasajero;
        this.vuelo = vuelo;
        this.asientos = asientos;
        this.montoBs = montoBs;
        this.motivo = motivo;
    }

    public static Boleto rechazado(String vuelo, String motivo) {
        return new Boleto(false, "", "", vuelo, 0, 0, motivo);
    }

    public boolean isConfirmado() { return confirmado; }
    public String getCodigoReserva() { return codigoReserva; }
    public String getPasajero() { return pasajero; }
    public String getVuelo() { return vuelo; }
    public int getAsientos() { return asientos; }
    public double getMontoBs() { return montoBs; }
    public String getMotivo() { return motivo; }

    @Override
    public String toString() {
        if (!confirmado) return "RECHAZADO (" + vuelo + "): " + motivo;
        return "BOLETO " + codigoReserva + " | " + pasajero + " | vuelo " + vuelo + " | " + asientos
                + " asiento(s) | Bs " + montoBs;
    }
}
