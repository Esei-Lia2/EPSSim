package simprocesos;

import java.util.Comparator;
import java.util.LinkedList;

public class Dmlfq extends Algoritmo {

    private LinkedList<Proceso> segundaCola = new LinkedList<>();
    private LinkedList<Proceso> terceraCola = new LinkedList<>();
    private int quantum_c1;
    private int quantum_c2;
    private int quantum_c3;
    private int contador = 1;
    private int lista_actual; // se mantiene esta variable para saber en qué cola hay que buscar procesos
    private int BTCorte = 10;

    public Dmlfq(String[] params) {
        super(params);
        BTCorte = Integer.parseInt(super.parametros[0]);
    }

    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        LinkedList<Proceso> cola_temp = new LinkedList<>();
        for (Proceso proceso : colaListos) {
            if (proceso.getAt() == 0) {
                if (proceso.getBt() <= BTCorte) {
                    cola_temp.add(proceso);

                } else {
                    segundaCola.add(proceso);
                }
            }
        }
        // Si hay procesos con BT > 10, se ejecuta el resto del método
        if (!segundaCola.isEmpty()) {
            //Ordenar la cola 2

            //segundaCola.sort(null);
            segundaCola.sort(Comparator.comparingInt(Proceso::getBt));
            c.ordenaciones++;
            //Coger los 2n/3 de los procesos para la cola 2; el resto para la cola 3
            // El BT del proceso 2n/3 de la cola es el quantum
            int index = (int) ((2 * (segundaCola.size() - 1)) / 3);
            quantum_c2 = (int) segundaCola.get(index).getBt();
            int total = segundaCola.size() - index - 1;
            for (int i = 0; i < total; i++) {
                //sacar para la tercera cola
                terceraCola.add(segundaCola.removeLast());
            }

            //Cálculos de quantums de las colas
            // El quantum de la cola 1 es fijo (debería ser por implementación, pero lo hacemos
            // igual que el BT donde se haya puesto el corte)
            this.quantum_c1 = BTCorte;
            if (!terceraCola.isEmpty()) {
                terceraCola.sort(null);
                this.quantum_c3 = (int) terceraCola.getLast().getBt();
            }

        }
        //Manda una cola FIFO que se va a ejecutar por round robin
        lista_actual = 1;
        return cola_temp;
    }

    public Proceso runAlgoritmo(Cpu c, LinkedList<Proceso> colaListos, LinkedList<Proceso> colaFinalizados) {
        if (c.processRunning != null) {
            // Check if the running process has finished
            if (c.processRunning.getRt() == 0) {
                c.processRunning.setEstado("finalizado");
                colaFinalizados.add(c.processRunning);
            } else {
                return c.processRunning;
            }
        }

        // 1. Check colaListos first
        if (!colaListos.isEmpty()) {
            c.setQuantum(quantum_c1);
            lista_actual = 1;
            return colaListos.remove();
        }

        // 2. If colaListos is empty, check segundaCola
        if (!segundaCola.isEmpty()) {
            if (contador >= 3 && !terceraCola.isEmpty()) {
                // Every third cycle, execute a process from terceraCola
                contador = 1;
                c.setQuantum(quantum_c3);
                lista_actual = 3;
                return terceraCola.remove();
            }
            // Otherwise, execute from segundaCola
            c.setQuantum(quantum_c2);
            lista_actual = 2;
            contador++;
            return segundaCola.remove();
        }

        // 3. If both colaListos and segundaCola are empty, move to terceraCola
        if (!terceraCola.isEmpty()) {
            c.setQuantum(quantum_c3);
            lista_actual = 3;
            return terceraCola.remove();
        }

        // If all queues are empty, return null
        return null;
    }

    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        // el quantum depende de la cola con la que se esté trabajando
        if (lista_actual == 1) {
            return quantum_c1;
        }
        if (lista_actual == 2) {
            return quantum_c2;
        }
        if (lista_actual == 3) {
            return quantum_c3;
        }
        return 0;
    }

    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        boolean ordenarColas = false;

        if (c.reloj == 0) {
            return colaListos; // Colas already initialized
        }

        int i = procesosNuevos.size();
        for (int j = 0; j < i; j++) {
            if (procesosNuevos.get(j).getAt() == c.reloj) {
                // Add the new process to the appropriate queue
                if (procesosNuevos.get(j).getBt() <= BTCorte) {
                    colaListos.add(procesosNuevos.get(j));
                } else {
                    segundaCola.add(procesosNuevos.get(j));
                    ordenarColas = true;
                }
            }
        }

        // **Recalculate Quantum if new processes were added to segundaCola**
        if (ordenarColas && !segundaCola.isEmpty()) {
            // 1. Sort segundaCola by burst time (SJF)
            segundaCola.sort(Comparator.comparingInt(Proceso::getBt));
            c.ordenaciones++;

            // 2. Recalculate quantum_c2 based on the new (2n/3)th process
            int index = (int) ((2 * (segundaCola.size() - 1)) / 3);
            quantum_c2 = segundaCola.get(index).getBt();

            // 3. Move last 1/3 of segundaCola to terceraCola
            int total = segundaCola.size() - index - 1;
            terceraCola.clear();  // Clear previous processes in third queue
            for (int h = 0; h < total; h++) {
                terceraCola.add(segundaCola.removeLast());
            }

            // 4. Recalculate quantum_c3 based on the longest remaining process
            if (!terceraCola.isEmpty()) {
                terceraCola.sort(Comparator.comparingInt(Proceso::getBt));
                quantum_c3 = terceraCola.getLast().getBt();
            }
        }

        return colaListos;
    }

    public boolean comprobarListos(LinkedList<Proceso> colaListos) {
        if (colaListos.isEmpty() && segundaCola.isEmpty() && terceraCola.isEmpty()) {
            return false;
        } else {
            return true;
        }
    }
    
    @Override
    public String getExplicacion() {
        StringBuilder str = new StringBuilder();
        str.append("# DMLFQ:\n"); 
        str.append("#arg (1): BT con el que se hace la clasificación en las 2 primeras colas. Por defecto es 10 según la descripción del algoritmo.");

        return str.toString();   
    }

}
