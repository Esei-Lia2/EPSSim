package simprocesos;

import java.util.LinkedList; 
  

public class Planificador {
    private String nombreAlgoritmo = "K-FACTOR";
    private Algoritmo a;
    private LinkedList<Proceso> procesos = new LinkedList<>();
    private LinkedList<Proceso> colaListos = new LinkedList<>();
    private LinkedList<Proceso> colaFinalizados = new LinkedList<>();
    private Cpu c;
    private int time_off = -1; // a partir de este valor ya no habrá nuevos procesos en el sistema
    int time = 0; // reloj del sistema (ciclos)
    private String [] parametros;
    
public void setParametros(String [] params){
    this.parametros = params;
}    

public String getAlgoritmo() {
    return nombreAlgoritmo;
}
public void setAlgoritmo(String nombreAlgoritmo) {
    this.nombreAlgoritmo = nombreAlgoritmo;
}

public boolean put(Proceso p){  // añade un proceso de la cola de listos.
    return procesos.add(p);
}
/**
 * Comprueba el AT de cada proceso y el que sea 0 lo añade a la cola de procesos listos
 * Configura el algoritmo de planificación que se va a usar
 */
public void inicializar(){
    // Inicializar la CPU
    this.c = new Cpu(); // Establece el quantum
    //Tenemos que comprobar hasta qué momento van a llegar procesos al sistema
    for (Proceso proceso : procesos) {
        if (proceso.getAt() > time_off) time_off = proceso.getAt();
        
    }
    time_off++;
    /** Aquí debemos crear el objeto Algoritmo correspondiente */
    // ejecuta el algoritmo según el valor de this.nombreAlgoritmo
    if (nombreAlgoritmo.equals("RR")){
        this.a = new RoundRobin(this.parametros); 
    }
    if (this.nombreAlgoritmo.equals("ADRR")){
        this.a = new Adrr(this.parametros); 
    }
    if (this.nombreAlgoritmo.equals("SJF")){
        this.a = new Sjf(this.parametros);
    }
    if (this.nombreAlgoritmo.equals("KFACTOR")){
        this.a = new K_Factor(this.parametros);
    }
    if (this.nombreAlgoritmo.equals("MMRRA")){
        this.a = new Mmrra(this.parametros);
        //Este algoritmo requiere el cálculo del quantum
        c.setQuantum(this.a.calcularQuantum(this.colaListos));
    }
    if (this.nombreAlgoritmo.equals("DMLFQ")){
        this.a = new Dmlfq(this.parametros);
        colaListos = a.inicializar(c,procesos);
    }
    if (this.nombreAlgoritmo.equals("ETS")){
        this.a = new EffectiveTimeSlice(this.parametros);
        // Ordenar los procesos por su tiempo de ráfaga al inicio
        procesos.sort((p1, p2) -> Integer.compare(p1.getBt(), p2.getBt()));
        c.ordenaciones++;
        // Calcular el quantum inicial
        c.setQuantum(this.a.calcularQuantum(procesos));
    }
    if (this.nombreAlgoritmo.equals("PBRR")) {
            this.a = new PriorityBasedRoundRobin(this.parametros);
    }
    if (nombreAlgoritmo.equals("IRR")) {
            this.a = new ImprovedRoundRobin(this.parametros);
    }
    if (nombreAlgoritmo.equals("MTSJRR")) {
            this.a = new MTSJRR(this.parametros);
            colaListos = a.inicializar(c, procesos);
    }
}

public void ejecutar(){
    // MIENTRAS HAYA PROCESOS EN LA COLA DE LISTOS o haya procesos pendientes de crearse
    boolean vanavenir = true;
    while (a.comprobarListos(colaListos) || !procesos.isEmpty() || !c.isFree() || vanavenir){
         // 1 - COMPROBAR SI LLEGAN PROCESOS AL SISTEMA
        this.colaListos = a.comprobarLlegada(c,this.procesos, this.colaListos);
        // cálculo del quantum (algunos algoritmo lo usarán)   
        //c.setQuantum(this.a.calcularQuantum(this.colaListos));
        
          if (a instanceof ImprovedRoundRobin) {
                // Recalcular quantums usando el método específico de ImprovedRoundRobin
                ((ImprovedRoundRobin) a).recalcularQuantums(c, colaListos);
                //System.out.println("llega al if del planificador");
            } else {
                // Para otros algoritmos usamos calcularQuantum con un argumento
                c.setQuantum(this.a.calcularQuantum(this.colaListos));
                if (a instanceof MTSJRR){
                    c.setMTSJRR(true);
                }
            }
        
//           System.out.println("Tiempo: " + this.time);
//            System.out.println("Cola de Listos: ");
//            for (Proceso p : colaListos) {
//                System.out.println("  Proceso: " + p.getNombre() + " | BT: " + p.getBt() + " | RT: " + p.getRt());
//            }
          
         
        if (!c.isFree()){// Si la CPU está ocupada            
            //Comprobar el estado del proceso en la CPU
            //System.out.println("El proceso "+ c.processRunning.getNombre()+ " del algoritmo "+ this.nombreAlgoritmo +" tiene remaining time de " + c.processRunning.getRt());
            if(c.processRunning.getRt() == 0){//termina el proceso
                c.processRunning.setCt(this.time);
                c.processRunning.setTt();
                c.processRunning.setWt();
                c.setFree(true);
                //System.out.println("El proceso "+ c.processRunning.getNombre()+ " del algoritmo "+ this.nombreAlgoritmo +" ha finalizado");
                //Decidir a donde van los procesos con el algoritmo elegido
                //System.out.println("Cola listos ahora mismo es: "+this.colaListos);
                c.setProcessRunning(a.runAlgoritmo(c, this.colaListos, this.colaFinalizados));
            } else{
                // Comprobar si el proceso ha agotado su quantum
                if(c.quantum == c.quantumConsumido){ // el proceso actual ha agotado su quantum
                    //System.out.println("Cuantum Finalizado es de: " + c.quantumConsumido);
                    c.setFree(true);
                    //Decidir a donde van los procesos con el algoritmo elegido
                    c.setProcessRunning(a.runAlgoritmo(c, this.colaListos, this.colaFinalizados));
                }
            }
        } else {
            //Asignar un nuevo proceso
            c.setProcessRunning(a.runAlgoritmo(c, this.colaListos, this.colaFinalizados));
        }
        // Se ejecuta 1 ciclo
        if (c.processRunning == null && vanavenir == false){
            //System.out.println("Ejecución finalizada");
            return;
        }
        
        
        if (c.processRunning != null) {
            c.processRunning.setRt(c.processRunning.getRt() - 1);
            c.quantumConsumido++;
        }
        
       
        this.time++; //pasa un ciclo de reloj
        c.reloj++;
        
        
        //Si no van a crearse nuevos procesos lo notificamos aquí
        if(c.reloj>=time_off) vanavenir = false;
        // DESCOMENTAR SIGUIENTE LÍNEA para imprimir datos para hacer gráfico de gantt
        //System.out.print(c.processRunning.getNombre());   
        //System.out.println("Van a venir: " + vanavenir);
    }
}

public String[] resultados(boolean detalle){
    //recoger número de procesos finalizados
    int np = colaFinalizados.size();
    float aTT = 0;
    float aWT = 0;
    
    StringBuilder sb = new StringBuilder();
    StringBuilder sbCsv = new StringBuilder();
    
//    if (np == 0) {
//        return "No hay procesos finalizados, por lo tanto, no se pueden calcular las métricas.";
//    }
    
    if (detalle){

        
        sb.append("\nALGORITHM --> ").append(this.nombreAlgoritmo).append("\n");
        sb.append("\nNAME\tTIME\tTIME\tTIME\tTIME\tTIME\n");
        sb.append("PROCESS\tARRIVAL\tEXECUTION\tFINALIZATION\tWAIT\tTOTAL\n");
        // Agregar encabezados a sbCsv
            sbCsv.append("Algoritmo,").append(this.nombreAlgoritmo).append("\n");
            sbCsv.append("Nombre,AT,BT,CT,WT,TT\n");
    }
    while(!colaFinalizados.isEmpty()){
        if (detalle){

        sb.append("\n").append(colaFinalizados.getFirst().getNombre());
        sb.append("   \tAT: ").append(colaFinalizados.getFirst().getAt());
        sb.append("   \tBT: ").append(colaFinalizados.getFirst().getBt());
        sb.append("   \tCT: ").append(colaFinalizados.getFirst().getCt());
        sb.append("   \tWT: ").append(colaFinalizados.getFirst().getWt());
        sb.append("   \tTT: ").append(colaFinalizados.getFirst().getTt());
        
        
        sbCsv.append("\n").append(colaFinalizados.getFirst().getNombre()).append(",");
        sbCsv.append(colaFinalizados.getFirst().getAt()).append(",");
        sbCsv.append(colaFinalizados.getFirst().getBt()).append(",");
        sbCsv.append(colaFinalizados.getFirst().getCt()).append(",");
        sbCsv.append(colaFinalizados.getFirst().getWt()).append(",");
        sbCsv.append(colaFinalizados.getFirst().getTt());
        

        }
        //Recoger datos
        aTT+=colaFinalizados.getFirst().getTt();
        aWT+=colaFinalizados.getFirst().getWt();
        colaFinalizados.remove();
    }
    if (detalle){

         
        sb.append("\n\nAverage TT = ").append(aTT / np);
        sb.append("\nAverage WT = ").append(aWT / np);
        
        sb.append("\nNumber of context changes = ").append(c.cambios);
        sb.append("\nNumber of times a Queue has been sorted = ").append(c.ordenaciones);
        sb.append("\n\n====================================================================================================================\n");
        
        sb.append("Parámetros específicos del algoritmo:\n");
        
        for (int i = 0; i < this.a.parametros.length; i++) {
            sb.append(parametros[i]).append("\n");
        }
        sb.append("\n\n====================================================================================================================\n");
        sb.append(a.getExplicacion());
                
        sbCsv.append("\nAverage TT, , , , ,").append(aTT / np).append("\n");
        sbCsv.append("Average WT, , , , ,").append(aWT / np).append("\n");
        sbCsv.append("Number of context changes, , , , ,").append(c.cambios).append("\n");
        sbCsv.append("Number of times a Queue has been sorted, , , , ,").append(c.ordenaciones).append("\n");
        sbCsv.append("\n");
    }
    return new String[]{sb.toString(), sbCsv.toString()};
}

}