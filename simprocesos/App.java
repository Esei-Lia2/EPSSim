package simprocesos;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

public class App {

    // Método para generar el tiempo de llegada (AT)
    private static int generarAt(int max) {
        return (int) Math.floor(Math.random() * (max + 1));
    }

    // Método para generar el burst time (BT)
    private static int generarBt(int min, int max) {
        return (int) Math.floor(Math.random() * (max - min + 1) + min);
    }

    public static void main(String[] args) {
        // Cargar propiedades desde el fichero de configuración
        Properties config = new Properties();
        try (FileInputStream in = new FileInputStream("config.properties")) {
            config.load(in);
        } catch (IOException e) {
            System.out.println("Error al cargar el archivo de configuración: " + e.getMessage());
            return;
        }

        // Obtener parámetros generales
        int numeroProcesos = Integer.parseInt(config.getProperty("numeroProcesos", "10"));
        int maxBT = Integer.parseInt(config.getProperty("maxBT", "10"));
        int maxWT = Integer.parseInt(config.getProperty("maxWT", "10"));

        // Convertir la lista de booleanos (separados por comas) en un arreglo boolean[]
        String boolResultadosStr = config.getProperty("bool_resultados", "true,true,true,true,true,true,true,true,true,true");
        String[] boolStrArray = boolResultadosStr.split(",");
        boolean[] bool_resultados = new boolean[boolStrArray.length];
        for (int i = 0; i < boolStrArray.length; i++) {
            bool_resultados[i] = Boolean.parseBoolean(boolStrArray[i].trim());
        }

        // Parámetros para la salida en archivos
        boolean bool_txt = Boolean.parseBoolean(config.getProperty("bool_txt", "false"));
        String nombreArchivo = config.getProperty("nombreArchivo", "resultados");
        boolean bool_csv = Boolean.parseBoolean(config.getProperty("bool_csv", "false"));
        String nombreCsv = config.getProperty("nombreCsv", "resultados");

        // Iniciar la simulación pasando también el objeto de configuración para los parámetros específicos
        try {
            iniciarSimulacion(numeroProcesos, maxBT, maxWT, bool_resultados,
                    bool_txt, nombreArchivo, bool_csv, nombreCsv, config);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Método que inicia la simulación.
     * Se asume que la clase Planificador posee un método setParametros(String[] parametros)
     * que permite configurar los parámetros específicos de cada algoritmo.
     */
    public static void iniciarSimulacion(int numeroProcesos, int maxBT, int maxWT, boolean[] bool_resultados,
                                         boolean bool_txt, String nombreArchivo, boolean bool_csv, String nombreCsv,
                                         Properties config)
            throws CloneNotSupportedException {

        // Se eliminan las interfaces gráficas y se trabaja directamente con la consola

        // Crear los planificadores para cada algoritmo
        Planificador pRoundRobin = new Planificador();
        Planificador pSJF = new Planificador();
        Planificador pADRR = new Planificador();
        Planificador pDMLFQ = new Planificador();
        Planificador pKFACTOR = new Planificador();
        Planificador pMMRRA = new Planificador();
        Planificador pETS = new Planificador();
        Planificador pPBRR = new Planificador();
        Planificador pIRR = new Planificador();
        Planificador pMTSJRR = new Planificador();

        // Crear los procesos y distribuirlos en cada planificador según la configuración
        for (int i = 1; i <= numeroProcesos; i++) {
            // Crear proceso con BT aleatorio entre 1 y maxBT y AT aleatorio entre 0 y maxWT
            Proceso p = new Proceso("P" + i, generarBt(1, maxBT), generarAt(maxWT));
            System.out.println("Proceso creado: " + p.getNombre() + ", BT: " + p.getBt() + ", AT: " + p.getAt());

            if (bool_resultados[0]) {
                pRoundRobin.put((Proceso) p.clone());
            }
            if (bool_resultados[1]) {
                pSJF.put((Proceso) p.clone());
            }
            if (bool_resultados[2]) {
                pADRR.put((Proceso) p.clone());
            }
            if (bool_resultados[3]) {
                pDMLFQ.put((Proceso) p.clone());
            }
            if (bool_resultados[4]) {
                pKFACTOR.put((Proceso) p.clone());
            }
            if (bool_resultados[5]) {
                pMMRRA.put((Proceso) p.clone());
            }
            if (bool_resultados[6]) {
                pETS.put((Proceso) p.clone());
            }
            if (bool_resultados[7]) {
                pPBRR.put((Proceso) p.clone());
            }
            if (bool_resultados[8]) {
                pIRR.put((Proceso) p.clone());
            }
            if (bool_resultados[9]) {
                pMTSJRR.put((Proceso) p.clone());
            }
        }

        // Configurar cada planificador con su algoritmo y los parámetros leídos desde el fichero
        if (bool_resultados[0]) {
            String rrParamsStr = config.getProperty("RR.parametros", "");
            String[] rrParams = rrParamsStr.isEmpty() ? new String[0] : rrParamsStr.split(",");
            pRoundRobin.setAlgoritmo("RR");
            pRoundRobin.setParametros(rrParams);
        }
        if (bool_resultados[1]) {
            String sjfParamsStr = config.getProperty("SJF.parametros", "");
            String[] sjfParams = sjfParamsStr.isEmpty() ? new String[0] : sjfParamsStr.split(",");
            pSJF.setAlgoritmo("SJF");
            pSJF.setParametros(sjfParams);
        }
        if (bool_resultados[2]) {
            String adrrParamsStr = config.getProperty("ADRR.parametros", "");
            String[] adrrParams = adrrParamsStr.isEmpty() ? new String[0] : adrrParamsStr.split(",");
            pADRR.setAlgoritmo("ADRR");
            pADRR.setParametros(adrrParams);
        }
        if (bool_resultados[3]) {
            String dmlfqParamsStr = config.getProperty("DMLFQ.parametros", "");
            String[] dmlfqParams = dmlfqParamsStr.isEmpty() ? new String[0] : dmlfqParamsStr.split(",");
            pDMLFQ.setAlgoritmo("DMLFQ");
            pDMLFQ.setParametros(dmlfqParams);
        }
        if (bool_resultados[4]) {
            String kfactorParamsStr = config.getProperty("KFACTOR.parametros", "");
            String[] kfactorParams = kfactorParamsStr.isEmpty() ? new String[0] : kfactorParamsStr.split(",");
            pKFACTOR.setAlgoritmo("KFACTOR");
            pKFACTOR.setParametros(kfactorParams);
        }
        if (bool_resultados[5]) {
            String mmrraParamsStr = config.getProperty("MMRRA.parametros", "");
            String[] mmrraParams = mmrraParamsStr.isEmpty() ? new String[0] : mmrraParamsStr.split(",");
            pMMRRA.setAlgoritmo("MMRRA");
            pMMRRA.setParametros(mmrraParams);
        }
        if (bool_resultados[6]) {
            String etsParamsStr = config.getProperty("ETS.parametros", "");
            String[] etsParams = etsParamsStr.isEmpty() ? new String[0] : etsParamsStr.split(",");
            pETS.setAlgoritmo("ETS");
            pETS.setParametros(etsParams);
        }
        if (bool_resultados[7]) {
            String pbrParamsStr = config.getProperty("PBRR.parametros", "");
            String[] pbrParams = pbrParamsStr.isEmpty() ? new String[0] : pbrParamsStr.split(",");
            pPBRR.setAlgoritmo("PBRR");
            pPBRR.setParametros(pbrParams);
        }
        if (bool_resultados[8]) {
            String irrParamsStr = config.getProperty("IRR.parametros", "");
            String[] irrParams = irrParamsStr.isEmpty() ? new String[0] : irrParamsStr.split(",");
            pIRR.setAlgoritmo("IRR");
            pIRR.setParametros(irrParams);
        }
        if (bool_resultados[9]) {
            String mtsjrrParamsStr = config.getProperty("MTSJRR.parametros", "");
            String[] mtsjrrParams = mtsjrrParamsStr.isEmpty() ? new String[0] : mtsjrrParamsStr.split(",");
            pMTSJRR.setAlgoritmo("MTSJRR");
            pMTSJRR.setParametros(mtsjrrParams);
        }

        // Inicializar los planificadores
        if (bool_resultados[0]) { pRoundRobin.inicializar(); }
        if (bool_resultados[1]) { pSJF.inicializar(); }
        if (bool_resultados[2]) { pADRR.inicializar(); }
        if (bool_resultados[3]) { pDMLFQ.inicializar(); }
        if (bool_resultados[4]) { pKFACTOR.inicializar(); }
        if (bool_resultados[5]) { pMMRRA.inicializar(); }
        if (bool_resultados[6]) { pETS.inicializar(); }
        if (bool_resultados[7]) { pPBRR.inicializar(); }
        if (bool_resultados[8]) { pIRR.inicializar(); }
        if (bool_resultados[9]) { pMTSJRR.inicializar(); }

        // Ejecutar las simulaciones para cada algoritmo seleccionado
        if (bool_resultados[0]) { pRoundRobin.ejecutar(); }
        if (bool_resultados[1]) { pSJF.ejecutar(); }
        if (bool_resultados[2]) { pADRR.ejecutar(); }
        if (bool_resultados[3]) { pDMLFQ.ejecutar(); }
        if (bool_resultados[4]) { pKFACTOR.ejecutar(); }
        if (bool_resultados[5]) { pMMRRA.ejecutar(); }
        if (bool_resultados[6]) { pETS.ejecutar(); }
        if (bool_resultados[7]) { pPBRR.ejecutar(); }
        if (bool_resultados[8]) { pIRR.ejecutar(); }
        if (bool_resultados[9]) { pMTSJRR.ejecutar(); }

        // Recopilar los resultados en dos formatos: texto plano y CSV
        StringBuilder resultadosString = new StringBuilder();
        StringBuilder resultadosCsv = new StringBuilder();

        if (bool_resultados[0]) {
            String[] resultados = pRoundRobin.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[1]) {
            String[] resultados = pSJF.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[2]) {
            String[] resultados = pADRR.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[3]) {
            String[] resultados = pDMLFQ.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[4]) {
            String[] resultados = pKFACTOR.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[5]) {
            String[] resultados = pMMRRA.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[6]) {
            String[] resultados = pETS.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[7]) {
            String[] resultados = pPBRR.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[8]) {
            String[] resultados = pIRR.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }
        if (bool_resultados[9]) {
            String[] resultados = pMTSJRR.resultados(true);
            resultadosString.append(resultados[0]);
            resultadosCsv.append(resultados[1]);
        }

        // Mostrar resultados en la consola
        System.out.println("===== Resultados de la simulación =====");
        System.out.println(resultadosString.toString());

        // Guardar resultados en archivo TXT
        if (bool_txt) {
            String carpeta = System.getProperty("user.dir");
            String direccionCompleta = carpeta + "/ArchivosTexto/" + nombreArchivo + ".txt";
            try (BufferedWriter escritor = new BufferedWriter(new FileWriter(direccionCompleta))) {
                escritor.write(resultadosString.toString());
            } catch (IOException ex) {
                System.out.println("Error al escribir en el archivo TXT: " + ex.getMessage());
            }
        }

        // Guardar resultados en archivo CSV
        if (bool_csv) {
            String carpeta = System.getProperty("user.dir");
            String direccionCompletaCsv = carpeta + "/ArchivosCsv/" + nombreCsv + ".csv";
            try (BufferedWriter escritorCsv = new BufferedWriter(new FileWriter(direccionCompletaCsv))) {
                escritorCsv.write(resultadosCsv.toString());
            } catch (IOException ex) {
                System.out.println("Error al escribir en el archivo CSV: " + ex.getMessage());
            }
        }
    }
}
