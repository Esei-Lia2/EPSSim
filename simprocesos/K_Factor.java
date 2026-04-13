package simprocesos;

import java.util.LinkedList;

public class K_Factor extends Algoritmo {

    private int k = 2; // Factor K con valor inicial de 2

    public K_Factor(String[] params) {
        super(params);
        k = Integer.parseInt(super.parametros[0]);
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
                // Puede seguir ejecutándose hasta que acabe su RT
                return c.processRunning;
                //System.out.println("El proceso "+ runningProceso.getNombre() +" está en la cola de Procesos Listos");
            }
        }
        // Comprueba si hay procesos en la cola de Listos
        if (colaListos.isEmpty()) {
            //System.out.println("\nNo quedan Procesos Listos");
            return null;
        }

        /**
         * Comparamos los dos primeros procesos de la cola para decidir cuál
         * será el siguiente if ( (K*P[1]) > (t+P[2]) ) Proceso P[2] se ejecuta
         * else Proceso P[1] se ejecuta
         *
         * ver A K-Factor CPU Scheduling Algorithm
         */
        int elegido = 0;
        if (colaListos.size() < 2) {
            return (Proceso) colaListos.remove();
        }
        if (k * colaListos.get(0).getBt() > c.reloj + colaListos.get(1).getBt()) {
            elegido = 1;
        } else {
            elegido = 0;
        }
        /**
         * Incremento del K-Factor en función del parámetro
         */
        if (super.parametros[1].equalsIgnoreCase("constant")) {
            // Aumento constante de K
            k++;
        } else if (super.parametros[1].equalsIgnoreCase("alternative") && c.processRunning != null) {
            // Aumento basado en el burst time del proceso en ejecución
            k += c.processRunning.getBt();
        }

        return (Proceso) colaListos.remove(elegido);
    }

    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        return -1;
    }

    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        return colaListos;
    }

    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        boolean siOrdenar = false;
        int i = procesosNuevos.size();
        for (int j = 0; j < i; j++) {
            if (procesosNuevos.get(j).getAt() == c.reloj) {
                colaListos.add(procesosNuevos.get(j));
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
    
    @Override
    public String getExplicacion() {
        StringBuilder str = new StringBuilder();
        str.append("# KFACTOR \n");
        str.append("# arg (1): factor K (por defecto es 2, que es lo que dice el algoritmo) \n");
        str.append("# arg (2): indica si el K factor se incrementa de forma constante (constant) o alterno (alternative)\n");

        return str.toString();
    }

}
