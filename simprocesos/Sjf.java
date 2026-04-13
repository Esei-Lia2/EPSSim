package simprocesos;

import java.util.LinkedList;

public class Sjf extends Algoritmo {

    public Sjf(String[] params) {
        super(params);
    }

    public Proceso runAlgoritmo(Cpu c, LinkedList<Proceso> colaListos, LinkedList<Proceso> colaFinalizados) {
        if (c.processRunning != null) {
            // Comprueba si el proceso actual ha finalizado
            if (c.processRunning.getRt() == 0) {
                // Lo añade al final de la cola de procesos finalizados
                c.processRunning.setEstado("finalizado");
                //System.out.println("El proceso "+ c.processRunning.getNombre() +" ha finalizado");
                colaFinalizados.add(c.processRunning);
            } else {
                // El proceso no ha terminado su ejecución, debe seguir en la CPU
                return (Proceso) c.processRunning;
            }
        }
        // saca el primer proceso listo
        if (colaListos.isEmpty()) {
            //System.out.println("\nNo quedan Procesos Listos");
            return null;
        }
        return (Proceso) colaListos.remove();
    }

    public LinkedList<Proceso> nuevoProceso(Cpu c, Proceso p, LinkedList<Proceso> colaListos) {
        colaListos.add(p);
        // System.out.println("El proceso "+p.getNombre()+" ha llegado al sistema.");
        colaListos.sort(null);
        c.ordenaciones++;
        return colaListos;
    }

    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        boolean siOrdenar = false;
        int i = procesosNuevos.size();
        for (int j = 0; j < i; j++) {
            if (procesosNuevos.get(j).getAt() == c.reloj) {
                colaListos.add(procesosNuevos.get(j));
                // Debug
                //System.out.println("El proceso "+procesosNuevos.get(j).getNombre()+" ha llegado al sistema.");
                siOrdenar = true;
            }
        }
        if (siOrdenar) {
            colaListos.sort(null);
            c.ordenaciones++;
        }
        return colaListos;
    }

    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        return -1;
    }

    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        return colaListos;
    }

    @Override
    public String getExplicacion() {
        return "SJF";
    }
}
