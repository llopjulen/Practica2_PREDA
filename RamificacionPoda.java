import java.util.ArrayList;
import java.util.Collections;
import java.util.PriorityQueue;
import java.io.*;

public class RamificacionPoda {
    private final Entrada datos;
    private final boolean traza;
    private final PrintStream out;
    

    public RamificacionPoda(Entrada datos, boolean traza, PrintStream out){
        this.datos = datos;
        this.traza = traza;
        this.out = out;
    }

    private ArrayList <Nodo> generarHijos(Nodo nodo){

        ArrayList<Nodo>hijos = new ArrayList<>();
        String actual = nodo.getCadenaActual();
        int k = nodo.getCarCoincidentes();

        /* Caso 1: las dos cadenas tienen letra en la posición k -> se comparan si coinciden: se avanza sin coste (un solo hijo)
           si no coinciden: se ramifica con las cuatro operaciones (borrado, sustitución, inserción e intercambio */

        if(k < actual.length() && k < datos.getY().length()){
            if(actual.charAt(k) == datos.getY().charAt(k)){
                hijos.add(new Nodo(actual, k+1, nodo.getCostes(), nodo, "Coinciden"));
            } else {
                String nueva = actual.substring(0, k) + actual.substring(k+1);          //Nueva cadena con el caracter borrado (el k+1 salta el caracter a sustituir)
                char c = actual.charAt(k);                                              //Caracter borrado
                hijos.add(new Nodo(nueva, k, nodo.getCostes() + datos.getCosteBorrado(), nodo, "Borrado de: " + c));

                char d = datos.getY().charAt(k);        //copio la letra de Y que quiero poner
                String sustituida = actual.substring(0,k) + d + actual.substring(k + 1);
                hijos.add(new Nodo(sustituida, k+1, nodo.getCostes() + datos.getCosteSustitucion(), nodo, "Sustitución de: " + c + " por: " + d));

                String insertada = actual.substring(0,k) + d + actual.substring(k);
                hijos.add(new Nodo(insertada, k + 1, nodo.getCostes() + datos.getCosteInsercion(), nodo, "Inserción de: " + d + " en: " + k));
                
                for(int j= k+1; j<actual.length(); j++){
                    if(actual.charAt(j) == d){
                        //tengo un String y quiero intercambiar dos letras, pero un String es inmutable, necesito pasarlo a char
                        char[] letras = actual.toCharArray();
                        char aux;
                        aux = letras[k];
                        letras[k] = letras[j];
                        letras[j] = aux;

                        String intercambiada = new String(letras);
                        hijos.add(new Nodo(intercambiada, k + 1, nodo.getCostes() + datos.getCosteIntercambio(), nodo, "Intercambio de las letras: " + aux + " y: " + letras[k]));
                    }
                }
            }
            /*Caso 2: actual se ha acabado pero a Y le faltan letras: solo puedo insertar la letra Y[k] */
        } else if(k >= actual.length() && k < datos.getY().length()){
            char d = datos.getY().charAt(k);
            String insertada = actual.substring(0, k) + d + actual.substring(k);
            hijos.add(new Nodo(insertada, k+1, nodo.getCostes() + datos.getCosteInsercion(), nodo, "Inserción de: " + d + " en: " + k));

            /*Caso 3: Y se ha acabado pero a actual le sobran letras: solo puedo borrar la letra actual[k]*/
        } else if(k < actual.length() && k >= datos.getY().length()) {
            char b = actual.charAt(k);
            String borrado = actual.substring(0,k) + actual.substring(k+1);
            hijos.add(new Nodo(borrado, k, nodo.getCostes() + datos.getCosteBorrado(), nodo, "Borrado de: " + b));
        }

        
        return hijos;
    } 

    public Nodo resolver(){
        //Nodo inicial, sin padre, cadena X, k=0, coste 0
        Nodo inicial = new Nodo(datos.getX(), 0, 0, null, "Inicio");

        //cola de nodos vivos, ordenanda por coste
        PriorityQueue<Nodo> vivos = new PriorityQueue<>((a,b) -> Integer.compare(a.getCostes() + estimacion(a), b.getCostes() + estimacion(b)));

        int mejorCoste = Integer.MAX_VALUE;
        Nodo mejorNodo = null;

        //meto el nodo inicial en la cola
        vivos.add(inicial);

        while (!vivos.isEmpty()){
            Nodo n = vivos.poll();
            
            if(traza){
                out.println("Saco: " + n.getCadenaActual() + " (k=" + n.getCarCoincidentes() + ", coste= "
                +n.getCostes() + ", estimacion=" + estimacion(n) + ")");
            }
            if(n.getCostes() + estimacion(n)>=mejorCoste){

                if(traza){
                    out.println("   Podado");
                }
                //Mientras no hay solucion, mejorCoste es infinito, asi la condicion no se cumple nunca y no se poda nada
                continue; //Me salto el resto de codigo de la vuelta y voy a sacar el nodo siguiente
            }
            if(n.getCarCoincidentes() == n.getCadenaActual().length() && n.getCarCoincidentes() == datos.getY().length()){
                mejorCoste = n.getCostes();
                mejorNodo = n;

                if(traza){
                    out.println("   Solucion con coste " + mejorCoste);
                }
            } else {
                for(Nodo h : generarHijos(n)){
                    if (h.getCostes() + estimacion(h) < mejorCoste){
                        vivos.add(h);

                        if(traza){
                            out.println("   Hijo: " + h.getAcciones() + " -> " + h.getCadenaActual());
                        }
                    }
                }
            }       
        }
        return mejorNodo;
    }

    //Camino de palabras seguido hasta la solución
    public ArrayList<String> camino (Nodo solucion){
        ArrayList<String> pasos = new ArrayList<>();
        Nodo nodo = solucion;

        while (nodo != null){
            //si es el nodo inicial apunto a la cadena o si su cadena es distinta a la de su padre
            if(nodo.getPadre() == null || !nodo.getCadenaActual().equals(nodo.getPadre().getCadenaActual())){
                pasos.add(nodo.getCadenaActual());
            }
            nodo = nodo.getPadre(); //subo un nivel
        }

        Collections.reverse(pasos);         //Doy la vuelta de X a Y porque subo desde el hijo hasta el padre
        return pasos;
    }

    /*Estimacion optimista del coste que aun falta desde este nodo
      Solo miro las letras sin resolver (desde k): si sobran letras hay que borrar
      la diferencia y si faltan hay que insertarlas. Sustituir e intercambiar
      no cambian longitud de la cadena asi que no se paga menos que esto*/
    private int estimacion(Nodo n){
        int restoActual = n.getCadenaActual().length() - n.getCarCoincidentes();
        int restoY = datos.getY().length() - n.getCarCoincidentes();

        if (restoActual > restoY){
            return (restoActual - restoY) * datos.getCosteBorrado();
        } else {
            return (restoY-restoActual) *datos.getCosteInsercion();
        }
    }
}
