package simprocesos;

import java.util.LinkedList;

public class RoundRobin extends Algoritmo {

    public RoundRobin(String[] params) {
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
                // Lo añade al final de la cola de procesos listos
                colaListos.add(c.processRunning);
                //System.out.println("El proceso "+ runningProceso.getNombre() +" está en la cola de Procesos Listos");
            }
        }
        // saca el primer proceso listo
        if (colaListos.isEmpty()) {
            //System.out.println("\nNo quedan Procesos Listos");
            return null;
        }
        return (Proceso) colaListos.remove();
    }

    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        //Si se da un valor de quantum se usa ese, si no, se calcula con la media de los BT de la los procesos listos
        
        if(super.parametros.length!=0){
            return Integer.parseInt(super.parametros[0]);
        }
        
        // El quantum será la media de los BT de los procesos listos
        if (colaListos.isEmpty()) {
            return -1;
        }
        int cont = 0;
        for (int i = 0; i < colaListos.size(); i++) {
            cont += colaListos.get(i).getBt();
        }
        return (int) (cont / colaListos.size());
    }

    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        return null;
    }

    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        int i = procesosNuevos.size();
        for (int j = 0; j < i; j++) {
            if (procesosNuevos.get(j).getAt() == c.reloj) {
                colaListos.add(procesosNuevos.get(j));
                // Debug
                //System.out.println("El proceso "+procesosNuevos.get(j).getNombre()+" ha llegado al sistema.");
            }
        }
        return colaListos;
    }

    @Override
    public String getExplicacion() {
        return "RR";
    }

}
