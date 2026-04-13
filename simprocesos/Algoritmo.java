package simprocesos;

import java.util.LinkedList;

public abstract class Algoritmo {
    
    protected String[] parametros;
    
    public Algoritmo (String [] params){
        this.parametros = params;
    }
    public abstract Proceso runAlgoritmo(Cpu c, LinkedList<Proceso> colaListos, LinkedList<Proceso> colaFinalizados);
    public abstract int calcularQuantum(LinkedList<Proceso> colaListos);
    public abstract LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos);
    public abstract LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesos, LinkedList<Proceso> colaListos);
    public boolean comprobarListos(LinkedList<Proceso> colaListos){
        return !colaListos.isEmpty();
    }
    
    public abstract String getExplicacion();
}
