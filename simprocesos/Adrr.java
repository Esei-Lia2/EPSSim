package simprocesos;

import java.util.LinkedList;

public class Adrr extends Algoritmo{

    public Adrr(String[] params) {
        super(params);
    }
    public Proceso runAlgoritmo(Cpu c, LinkedList<Proceso> colaListos, LinkedList<Proceso> colaFinalizados) {
        if (c.processRunning != null){ // Comprueba si el proceso actual ha finalizado
            if (c.processRunning.getRt() == 0){
                // Lo añade al final de la cola de procesos finalizados
                c.processRunning.setEstado("finalizado");
                //System.out.println("El proceso "+ c.processRunning.getNombre() +" ha finalizado");
                colaFinalizados.add(c.processRunning);
            }else {// Comprobamos si puede seguir ejecutandose o no
                
                int divisorQ = 2; //Por defecto se queda si es menos de la mitad del Q
                
                if(super.parametros.length != 0){
                    divisorQ = Integer.parseInt(super.parametros[0]);
                }
                
                if (c.processRunning.getRt() < (c.quantum/divisorQ)){ // El proceso puede quedarse en la CPU
                    return c.processRunning;

                } else colaListos.add(c.processRunning); //System.out.println("El proceso "+ runningProceso.getNombre() +" está en la cola de Procesos Listos");
            }
        }
        // saca el primer proceso listo
        if (colaListos.isEmpty()) {
            //System.out.println("\nNo quedan Procesos Listos");
            return null;
        }
        return colaListos.remove();
    }

    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        // El quantum será la media de los BT de los procesos listos
        if (colaListos.isEmpty()) return -1;
        int cont=0;
        for (int i = 0 ; i<colaListos.size();i++){
            cont+=colaListos.get(i).getBt();
        }
		return (cont / colaListos.size());
    }

    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        return colaListos;
    }

    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        int i = procesosNuevos.size();
        for (int j=0;j<i;j++) {
            if (procesosNuevos.get(j).getAt() == c.reloj){
                colaListos.add(procesosNuevos.get(j));
            }
        }
        return colaListos;
    }

    @Override
    public String getExplicacion() {
        StringBuilder str = new StringBuilder();
        str.append("# ADRR:\n"); 
        str.append("# arg (1): por defecto 2 (valor que se usa para dividir el Q; 2 = mitad; 3 = 1/3)");

        return str.toString();   
    }
    
}
