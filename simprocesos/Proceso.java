package simprocesos;

public class Proceso implements Comparable<Proceso>, Cloneable{
    String nombre;
    String estado = "listo"; // "listo" / "finalizado"

    int bt;       //Burst Time
    int at = 0;   //Arrival Time
    int ct;       //Completion Time
    int tt;       //Turnaround Time
    int rt; //Remaining Time
    int wt; //Waiting Time
    
    public int getWt() {
      return wt;
    }
    public void setWt() {
      this.wt = this.tt - this.bt;
    }
    public String getNombre() {
      return nombre;
    }
    public void setNombre(String nombre) {
      this.nombre = nombre;
    }
    public String getEstado() {
      return estado;
    }
    public void setEstado(String estado) {
      this.estado = estado;
    }
    public int getBt() {
      return bt;
    }
    public void setBt(int bt) {
      this.bt = bt;
    }
    public int getAt() {
      return at;
    }
    public void setAt(int at) {
      this.at = at;
    }
    public int getCt() {
      return ct;
    }
    public void setCt(int ct) {
      this.ct = ct;
    }
    public int getTt() {
      return tt;
    }
    public void setTt() {
      this.tt = this.ct - this.at;
    }
    public int getRt() {
      return rt;
    }
    public void setRt(int rt) {
      this.rt = rt;
    }
    public Proceso(String nombre, int bt, int at) {
      this.nombre = nombre;
      this.bt = bt;
      this.at = at;
      this.rt = bt;
    }
    public Proceso(String nombre, int bt) {
      this.nombre = nombre;
      this.bt = bt;
      this.rt = bt;
    }


    public int compareTo(Proceso o) {
      if (rt < o.getRt()){
        return -1;
      }
      if (rt > o.getRt()){
        return 1;
      }
      return 0;
    }

    public Object clone() throws CloneNotSupportedException 
   {
      return (Proceso)super.clone();
   }
}


