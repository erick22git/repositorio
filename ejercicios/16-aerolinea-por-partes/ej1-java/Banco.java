import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Banco extends UnicastRemoteObject implements IBanco {

    static final double LIMITE_DIARIO = 4000;

    private final Map<String, Double> saldos = new HashMap<>();
    private final Map<String, Double> cobradoHoy = new HashMap<>();
    private int correlativo = 0;

    public Banco() throws RemoteException {
        super();
        saldos.put("1001", 3000.0);
        saldos.put("1002", 2000.0);
        saldos.put("1003", 9000.0);
        saldos.put("1004", 200.0);
        saldos.put("1005", 12000.0);
    }

    @Override
    public synchronized Cobro Cobrar(String ci, double montoBs) throws RemoteException {
        System.out.println("Cobrar " + ci + " Bs " + montoBs);
        double saldo = saldos.getOrDefault(ci, 0.0);
        if (montoBs <= 0 || saldo < montoBs) return new Cobro(false, "", "Saldo insuficiente", saldo);

        String clave = ci + "|" + LocalDate.now();
        double yaCobrado = cobradoHoy.getOrDefault(clave, 0.0);
        if (yaCobrado + montoBs > LIMITE_DIARIO) return new Cobro(false, "", "Límite diario excedido", saldo);

        saldos.put(ci, saldo - montoBs);
        cobradoHoy.put(clave, yaCobrado + montoBs);
        correlativo++;
        String codigo = String.format("T-%04d", correlativo);
        System.out.println("  aprobado " + codigo + ", saldo Bs " + saldos.get(ci) + ", cobrado hoy Bs " + cobradoHoy.get(clave));
        return new Cobro(true, codigo, "", saldos.get(ci));
    }
}
