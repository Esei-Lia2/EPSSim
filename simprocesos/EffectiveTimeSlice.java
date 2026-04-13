package simprocesos;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Arrays;

public class EffectiveTimeSlice extends Algoritmo {

    private int procesosEjecutadosEnRonda = 0; // Contador de procesos ejecutados en la ronda actual
    private int totalProcesos = 0; // Número total de procesos
    private boolean primerCiclo = true; // Indica si es la primera iteración del algoritmo

    // Parámetros configurables
    private double alpha = 1.0; // Factor de ajuste del Quantum
    private int Q_min = 5; // Umbral mínimo de Quantum
    private int Q_max = 100; // Umbral máximo de Quantum
    private boolean moverAlFinal = true; // Configurable: true para mover procesos al final, false para mantener su posición
    private MetodoQuantum metodoQuantum = MetodoQuantum.MEDIA;
    private double percentil = 0.75; // Percentil usado si se elige ese método

    // Métodos de cálculo del Quantum
    private enum MetodoQuantum {
        MEDIA, MEDIANA, PERCENTIL
    }

    public EffectiveTimeSlice(String[] params) {
        super(params);
        alpha = Double.parseDouble(super.parametros[0]);
        Q_min = Integer.parseInt(super.parametros[1]);
        Q_max = Integer.parseInt(super.parametros[2]);
        metodoQuantum = MetodoQuantum.valueOf(super.parametros[3]);
        percentil = Double.parseDouble(super.parametros[4]);
        moverAlFinal = Boolean.getBoolean(super.parametros[5]);
    }

    @Override
    public Proceso runAlgoritmo(Cpu c, LinkedList<Proceso> colaListos, LinkedList<Proceso> colaFinalizados) {
        if (primerCiclo) {
            inicializar(c, colaListos);
            primerCiclo = false;
        }

        if (c.processRunning != null) {
            if (c.processRunning.getRt() == 0) {
                c.processRunning.setEstado("finalizado");
                colaFinalizados.add(c.processRunning);
            } else {
                if (moverAlFinal) {
                    colaListos.add(c.processRunning); // Mover al final
                } else {
                    colaListos.addFirst(c.processRunning); // Mantener en su posición
                }
            }
            procesosEjecutadosEnRonda++;
        }

        // Si la cola de procesos listos está vacía, finaliza.
        if (colaListos.isEmpty()) {
            return null;
        }

        // Comprueba si se han ejecutado todos los procesos de la iteración
        if (procesosEjecutadosEnRonda >= totalProcesos) {
            recalcularQuantum(c, colaListos);
            procesosEjecutadosEnRonda = 0;
        }

        // Saca el primer proceso listo
        return colaListos.remove();
    }

    @Override
    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        if (colaListos.isEmpty()) {
            return -1;
        }
        int[] burstTimes = colaListos.stream().mapToInt(Proceso::getRt).sorted().toArray();

        int quantumCalculado;
        switch (metodoQuantum) {
            case MEDIA:
                quantumCalculado = Arrays.stream(burstTimes).sum() / burstTimes.length;
                break;
            case MEDIANA:
                quantumCalculado = burstTimes[burstTimes.length / 2];
                break;
            case PERCENTIL:
                int index = (int) (percentil * burstTimes.length);
                quantumCalculado = burstTimes[Math.min(index, burstTimes.length - 1)];
                break;
            default:
                quantumCalculado = -1;
        }

        // Aplicar factor de ajuste y limitar dentro de Q_min y Q_max
        quantumCalculado = (int) (alpha * quantumCalculado);
        return Math.max(Q_min, Math.min(quantumCalculado, Q_max));
    }

    @Override
    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        int size = procesosNuevos.size();
        for (int i = 0; i < size; i++) {
            if (procesosNuevos.get(i).getAt() == c.reloj) {
                colaListos.add(procesosNuevos.get(i));
                totalProcesos++;
            }
        }
        return colaListos;
    }

    @Override
    public boolean comprobarListos(LinkedList<Proceso> colaListos) {
        return !colaListos.isEmpty();
    }

    public void recalcularQuantum(Cpu c, LinkedList<Proceso> colaListos) {
        if (colaListos.isEmpty()) {
            return;
        }
        c.setQuantum(calcularQuantum(colaListos));
    }

    @Override
    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        // Ordenar la cola de listos por tiempo de ráfaga (BT) en orden ascendente
        Collections.sort(colaListos, Comparator.comparingInt(Proceso::getBt));

        // Calcular el Quantum inicial basado en la estrategia seleccionada
        c.setQuantum(calcularQuantum(colaListos));

        // Inicializar el número total de procesos
        totalProcesos = colaListos.size();

        return colaListos;
    }

    @Override
    public String getExplicacion() {
        StringBuilder str = new StringBuilder();
        str.append("# ETS: La implementación base, no utiliza parámetros externos. \n");
        str.append("# arg (1): alpha: Factor de ajuste del Quantum \n");
        str.append("# arg (2/3): Qmin, Qmax: Umbral mínimo y máximo para el Quantum\n");
        str.append("# arg (4): Método de cálculo del Quantum: Media, Mediana o Percentil. \n");
        str.append("# arg (5): Si se escoge percentil: Indicar el percentil usado\n");
        str.append("# arg (6): Método de reubicación de procesos en la cola: true: mover procesos al final; false: mantiene su posición\n");

        return str.toString();
    }
}
