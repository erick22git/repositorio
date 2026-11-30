import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Manifiesto {

    static void aplicar(HashMap<String, List<String>> manifiesto, String texto) {
        String[] p = texto.split(":");
        synchronized (manifiesto) {
            if (p[0].equals("PASAJERO") && p.length == 5) {
                manifiesto.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p[2] + ":" + p[3] + ":" + p[4] + ":confirmado");
            } else if (p[0].equals("ABORDAR") && p.length == 2) {
                for (List<String> lista : manifiesto.values()) {
                    for (int i = 0; i < lista.size(); i++) {
                        if (lista.get(i).startsWith(p[1] + ":")) lista.set(i, lista.get(i).replace(":confirmado", ":abordado"));
                    }
                }
            }
        }
    }

    static boolean existe(Map<String, List<String>> manifiesto, String ci) {
        synchronized (manifiesto) {
            for (List<String> lista : manifiesto.values()) {
                for (String fila : lista) if (fila.startsWith(ci + ":")) return true;
            }
        }
        return false;
    }

    static void imprimir(Map<String, List<String>> manifiesto, String vuelo) {
        List<String> lista;
        synchronized (manifiesto) {
            lista = new ArrayList<>(manifiesto.getOrDefault(vuelo, new ArrayList<>()));
        }
        System.out.println("Manifiesto " + vuelo + " (" + lista.size() + " pasajero/s):");
        for (String fila : lista) {
            String[] p = fila.split(":");
            System.out.println("   " + p[0] + "  " + p[1] + "  " + p[2] + " asiento/s  " + p[3].toUpperCase());
        }
    }
}
