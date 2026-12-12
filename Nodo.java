public class Nodo {
    private String actual;          //La cadena en un punto
    private int k;                 //Los caracteres que coinciden con Y
    private int coste;            //Suma de los costes aplicados
    private Nodo padre;          //Tengo que saber de que nodo vengo, null para la raíz
    private String accion;      //Para saber lo que he hecho (lo necesito para la traza y la salida)

    public Nodo(String actual, int k, int coste, Nodo padre, String accion){
        this.actual = actual;
        this.k = k;
        this.coste = coste;
        this.padre = padre;    
        this.accion = accion;
    }
    
    public String getCadenaActual(){
        return actual;
    }

    public int getCarCoincidentes(){
        return k;
    }

    public int getCostes(){
        return coste;
    }

    public Nodo getPadre(){
        return padre;
    }

    public String getAcciones(){
        return accion;
    }
}
