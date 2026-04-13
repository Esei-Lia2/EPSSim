package simprocesos;

import java.util.*;

public class ImprovedRoundRobin extends Algoritmo {
    
    private int procesosEjecutadosEnRonda = 0;
    private int totalProcesos = 0;
    private int numeroRondas = 0;
    private boolean nuevaRonda = true;
    private HashMap<Proceso, Integer> quantumMap = new HashMap<>();
    private MetodoQuantum metodoQuantum; // Puede ser "media", "mediana" o "moda"

    public ImprovedRoundRobin(String[] params) {
        super(params);
        this.metodoQuantum = MetodoQuantum.valueOf(super.parametros[0].toUpperCase());
    }
    
    // Métodos de cálculo del Quantum
    private enum MetodoQuantum {
        MEDIA, MEDIANA, MODA
    }

    @Override
    public Proceso runAlgoritmo(Cpu c, LinkedList<Proceso> colaListos, LinkedList<Proceso> colaFinalizados) {
        if (totalProcesos == 0) {
            totalProcesos = colaListos.size();
        }

        if (c.processRunning != null) {
            if (c.processRunning.getRt() == 0) {
                c.processRunning.setEstado("finalizado");
                colaFinalizados.add(c.processRunning);
                c.eliminarQuantumDeProceso(c.processRunning);
                procesosEjecutadosEnRonda++;
            } else {
                colaListos.add(c.processRunning);
            }
        }

        if (colaListos.isEmpty()) {
            return null;
        }

        if (nuevaRonda) {
            numeroRondas++;
            ordenarPorSJF(colaListos);
            recalcularQuantums(c, colaListos);
            nuevaRonda = false;
        }

        Proceso procesoSeleccionado = colaListos.removeFirst();
        int quantum = quantumMap.getOrDefault(procesoSeleccionado, calcularQuantum(procesoSeleccionado, colaListos));
        c.setQuantum(procesoSeleccionado, quantum);
        return procesoSeleccionado;
    }

    public void recalcularQuantums(Cpu c, LinkedList<Proceso> colaListos) {
        if (procesosEjecutadosEnRonda >= totalProcesos) {
            for (Proceso proceso : colaListos) {
                int nuevoQuantum = calcularQuantum(proceso, colaListos);
                quantumMap.put(proceso, nuevoQuantum);
                c.setQuantum(proceso, nuevoQuantum);
            }
            procesosEjecutadosEnRonda = 0;
            nuevaRonda = true;
        }
    }

    private void ordenarPorSJF(LinkedList<Proceso> colaListos) { 
        colaListos.sort(Comparator.comparingInt(Proceso::getBt));
    }

    public int calcularQuantum(Proceso proceso, LinkedList<Proceso> colaListos) {
        if (colaListos.isEmpty()) return 1;
        
        List<Integer> burstTimes = new ArrayList<>();
        for (Proceso p : colaListos) {
            burstTimes.add(p.getBt());
        }
        
        int quantum = switch (metodoQuantum) {
            case MEDIANA -> calcularMediana(burstTimes);
            case MODA -> calcularModa(burstTimes);
            default -> calcularMedia(burstTimes);
        };
        
        return Math.max(quantum, 1);
    }

    private int calcularMedia(List<Integer> valores) {
        return valores.stream().mapToInt(Integer::intValue).sum() / valores.size();
    }

    private int calcularMediana(List<Integer> valores) {
        Collections.sort(valores);
        int mitad = valores.size() / 2;
        if (valores.size() % 2 == 0) {
            return (valores.get(mitad - 1) + valores.get(mitad)) / 2;
        } else {
            return valores.get(mitad);
        }
    }

    private int calcularModa(List<Integer> valores) {
        HashMap<Integer, Integer> frecuencia = new HashMap<>();
        for (int v : valores) {
            frecuencia.put(v, frecuencia.getOrDefault(v, 0) + 1);
        }
        return Collections.max(frecuencia.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    @Override
    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        for (Proceso proceso : procesosNuevos) {
            if (proceso.getAt() == c.reloj) {
                colaListos.add(proceso);
                totalProcesos++;
            }
        }
        return colaListos;
    }

    @Override
    public boolean comprobarListos(LinkedList<Proceso> colaListos) {
        return !colaListos.isEmpty();
    }

    @Override
    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        return colaListos;
    }

    @Override
    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public String getExplicacion() {
        StringBuilder str = new StringBuilder();
        str.append("# # IRR: \n");
        str.append("# arg (1): Método para calcular el quantum. El algoritmo base dice media. Puede ser mediana y moda. \n");
        return str.toString();
    }
}
