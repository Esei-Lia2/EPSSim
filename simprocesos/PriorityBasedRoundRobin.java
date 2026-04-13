package simprocesos;

import java.io.*;
import java.util.*;

public class PriorityBasedRoundRobin extends Algoritmo {

    private static int prioridadMaxima;
    private static int prioridadMinima;
    private final HashMap<Proceso, Integer> prioridades = new HashMap<>(); // Mapa de prioridades
    private final HashMap<String, Integer> prioridadesManuales = new HashMap<>(); // Prioridades manuales
    private int quantumBase = 4; // Quantum base para los procesos
    private int quantumIncremento = 2; // Incremento de quantum por prioridad alta
    private int totalProcesos = 0;
    private boolean nuevaRonda = true;
    private boolean quantumFijo; // Bandera para usar quantum fijo
    private int quantumFijoValor; // Valor fijo del quantum

    public PriorityBasedRoundRobin(String[] params) {
        super(params);
        quantumFijo = TipoQuantum.valueOf(super.parametros[0]).equals(TipoQuantum.FIXED);
        quantumFijoValor = Integer.parseInt(super.parametros[1]);
        quantumBase = Integer.parseInt(super.parametros[2]);
        quantumIncremento = Integer.parseInt(super.parametros[3]);
        prioridadMinima = Integer.parseInt(super.parametros[4]);
        prioridadMaxima = Integer.parseInt(super.parametros[5]);
    }

    private enum TipoQuantum {
        FIXED, VARIABLE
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
            } else {
                colaListos.add(c.processRunning);
            }
        }

        if (colaListos.isEmpty()) {
            return null;
        }

        if (nuevaRonda) {
            ordenarPorPrioridad(colaListos);
            nuevaRonda = false;
        }

        Proceso procesoSeleccionado = colaListos.removeFirst();
        int quantumProceso;
        if (quantumFijo) {
            quantumProceso = quantumFijoValor;
        } else {
            int prioridad = prioridades.getOrDefault(procesoSeleccionado, prioridadMinima);
            quantumProceso = quantumBase + (prioridad * quantumIncremento / prioridadMaxima);
        }
        c.setQuantum(Math.max(quantumBase, quantumProceso));

        return procesoSeleccionado;
    }

    private void ordenarPorPrioridad(LinkedList<Proceso> colaListos) {
        colaListos.sort((p1, p2) -> Integer.compare(prioridades.getOrDefault(p2, prioridadMinima), prioridades.getOrDefault(p1, prioridadMinima)));
    }

    @Override
    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        for (Proceso proceso : procesosNuevos) {
            if (proceso.getAt() == c.reloj) {
                colaListos.add(proceso);
                if (!prioridades.containsKey(proceso)) {
                    int prioridad = prioridadesManuales.getOrDefault(proceso.getNombre(), new Random().nextInt((prioridadMaxima - prioridadMinima) + 1) + prioridadMinima);
                    prioridades.put(proceso, prioridad);
                }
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
    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        return -1;
    }

    @Override
    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        return colaListos;
    }

    @Override
    public String getExplicacion() {
        StringBuilder str = new StringBuilder();
        str.append("# PBRR \n");
        str.append("# arg (1) si queremos quantum fijo o variable: FIXED, VARIABLE\n");
        str.append("# arg (2) si queremos quantum fijo, indica el valor de ese quantum\n");
        str.append("# arg (3) si queremos quantum variable, se indica el valor que se toma de base para generar el quantum dinámico\n");
        str.append("# arg (4) incremento de cada vez que se modifica el quantum\n");
        str.append("# arg (5) prioridad mínima (menor valor, mayor prioridad) -- Este es el más prioritario\n");
        str.append("# arg (6) prioridad máxima (menor valor, mayor prioridad)\n");

        return str.toString();
    }
}
