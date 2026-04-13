package simprocesos;

import java.util.HashMap;
import java.util.Map;
import simprocesos.Planificador;

public class Cpu {
    boolean free = true;
    Proceso processRunning = null;
    int quantum = 10; // Valor por defecto del quantum en ms.
    int quantumConsumido = 0;
    int reloj = 0;
    int cambios = 0;
    int ordenaciones = 0;
    boolean MTSJRR = false;
    int contador = 0;

    // Mapa para almacenar el quantum específico por proceso
    private Map<Proceso, Integer> quantumPorProceso = new HashMap<>();
    private boolean usarQuantumEspecifico = false; // Indica si se debe usar quantum específico

    public Cpu(int q) {
        this.quantum = q;
    }

    public Cpu() {
    }

    public boolean isFree() {
        return free;
    }

    public void setFree(boolean free) {
        this.free = free;
    }

    public Proceso getProcessRunning() {
        return processRunning;
    }
    
    public void setMTSJRR(boolean esMTSJRR){
        MTSJRR = esMTSJRR;
    }

    /*
    Establece el proceso actual en ejecución en la CPU. 
    Si se establece un nuevo proceso, incrementa el contador de cambios de contexto. 
    Si se establece en null, marca la CPU como libre.
    */
    public void setProcessRunning(Proceso processRunning) {
        if (processRunning != null && processRunning.equals(this.processRunning)) {
            if(!MTSJRR){
            cambios--;
            }
        }
        this.processRunning = processRunning;
        if(!MTSJRR){
            cambios++;
            }
        this.setFree(false);
        this.quantumConsumido = 0;
        if (processRunning == null) {
            this.setFree(true);
            //System.out.println("Proceso igual a null");
        }
    }

    // Obtener el quantum actual
    public int getQuantum() {
        if (usarQuantumEspecifico && processRunning != null) {
            return quantumPorProceso.getOrDefault(processRunning, this.quantum);
        }
        return this.quantum;
    }

    // Establecer un quantum común
    public void setQuantum(int quantum) {
        this.quantum = quantum;
        this.usarQuantumEspecifico = false;
    }

    // Establecer un quantum específico para un proceso
    public void setQuantum(Proceso proceso, int quantum) {
        this.quantumPorProceso.put(proceso, quantum);
        this.usarQuantumEspecifico = true;
    }

    // Método para eliminar un proceso del mapa cuando se completa
    public void eliminarQuantumDeProceso(Proceso proceso) {
        this.quantumPorProceso.remove(proceso);
    }
}
