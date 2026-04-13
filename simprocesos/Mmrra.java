package simprocesos;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class Mmrra extends Algoritmo {

    private LinkedList<Proceso> segundaCola = new LinkedList<>();

    // Enumerado para los métodos de cálculo
    public enum MetodoCalculo {
        MEDIAN, MEAN, MODE;

        public static MetodoCalculo fromString(String value) {
            try {
                return MetodoCalculo.valueOf(value.toUpperCase());
            } catch (IllegalArgumentException e) {
                return MEDIAN; // Valor por defecto si el parámetro no es válido
            }
        }
    }

    public Mmrra(String[] params) {
        super(params);
    }

    public Proceso runAlgoritmo(Cpu c, LinkedList<Proceso> colaListos, LinkedList<Proceso> colaFinalizados) {
        if (c.processRunning != null) {
            if (c.processRunning.getRt() == 0) {
                c.processRunning.setEstado("finalizado");
                colaFinalizados.add(c.processRunning);
            } else {
                int peso = super.parametros.length == 0 ? 20 : Integer.parseInt(super.parametros[0]);

                if (c.processRunning.getRt() <= (c.processRunning.getBt() * peso / 100)) {
                    return c.processRunning;
                } else {
                    segundaCola.add(c.processRunning);
                }
            }
        }

        if (colaListos.isEmpty()) {
            if (!segundaCola.isEmpty()) {
                return segundaCola.remove();
            }
            return null;
        }
        return colaListos.remove();
    }

    public int calcularQuantum(LinkedList<Proceso> colaListos) {
        if (colaListos.isEmpty()) {
            return -1;
        }

        MetodoCalculo metodo = MetodoCalculo.fromString(super.parametros[1]);
        double computedValue = 0.0;

        switch (metodo) {
            case MEDIAN:
                int index = colaListos.size() / 2;
                if (colaListos.size() % 2 != 0) {
                    computedValue = colaListos.get(index).getBt();
                } else {
                    computedValue = (colaListos.get(index).getBt() + colaListos.get(index - 1).getBt()) / 2.0;
                }
                break;

            case MEAN:
                double suma = 0;
                for (Proceso p : colaListos) {
                    suma += p.getBt();
                }
                computedValue = suma / colaListos.size();
                break;

            case MODE:
                Map<Integer, Integer> frecuencia = new HashMap<>();
                for (Proceso p : colaListos) {
                    int bt = p.getBt();
                    frecuencia.put(bt, frecuencia.getOrDefault(bt, 0) + 1);
                }
                int moda = colaListos.getFirst().getBt();
                int maxFrecuencia = 0;
                for (Map.Entry<Integer, Integer> entrada : frecuencia.entrySet()) {
                    if (entrada.getValue() > maxFrecuencia) {
                        maxFrecuencia = entrada.getValue();
                        moda = entrada.getKey();
                    }
                }
                computedValue = moda;
                break;
        }

        return (int) Math.sqrt(computedValue * colaListos.getLast().getBt());
    }

    public LinkedList<Proceso> inicializar(Cpu c, LinkedList<Proceso> colaListos) {
        return colaListos;
    }

    public LinkedList<Proceso> comprobarLlegada(Cpu c, LinkedList<Proceso> procesosNuevos, LinkedList<Proceso> colaListos) {
        int i = procesosNuevos.size();
        for (int j = 0; j < i; j++) {
            if (procesosNuevos.get(j).getAt() == c.reloj) {
                colaListos.add(procesosNuevos.get(j));
            }
        }
        return colaListos;
    }

    public boolean comprobarListos(LinkedList<Proceso> colaListos) {
        return !colaListos.isEmpty() || !segundaCola.isEmpty();
    }

    @Override
    public String getExplicacion() {
        StringBuilder str = new StringBuilder();
        str.append("# MMRRA \n");
        str.append("# arg (1): Por defecto 20. Porcentaje de tiempo que queda de ejecución para mover o no a la cola secundaria \n");
        str.append("# arg (2): Se pueden usar MEDIAN, MEAN (promedio), MODE. No se debe dejar vacío\n");

        return str.toString();
    }
}
