import java.io.*;

public class CosteCadenas {
    public static void main(String[] args) {
        boolean traza = false;      //opcion -t
        boolean help = false;       //opción -h
        String entrada = null;      //fichero de entrada
        String salida = null;       //fichero de salida
        PrintStream out = System.out;
        Entrada datos = null;

        for (int i = 0; i < args.length; i++){
            if (args[i].equals("-t")){
                traza = true;
            } else if(args[i].equals("-h")){
                help = true;
            } else if (args[i].startsWith("-")){
                System.out.println("Error, opción no conocida, si necesita ayuda pulse -h");
                return;
            } else if (entrada == null){
                entrada = args[i];
            } else if (salida == null){
                salida = args[i];
            } else {
                //Si ya tenia entrada y salida:
                System.out.println("Error, entrada y salida ya han sido declaradas");
                return;
            }
        }

        if(help){
            System.out.println("SINTAXIS: CosteCadenas [-t][-h] [fichero entrada] [fichero salida]");
            System.out.println("-t Traza cada paso");
            System.out.println("-h Muestra esta ayuda");
            System.out.println("[fichero entrada] Palabras X,Y y los costes");
            System.out.println("[fichero salida] Pasos realizados, y coste final");
            return;
        }
        if(entrada == null){
            System.out.println("Error: falta el fichero de entrada, si necesita ayuda pulse -h");
            return;
        }

        try {
            datos = new Entrada(entrada);
        } catch (IllegalArgumentException e) {
            //Se lee el fichero pero los datos están mal
            System.out.println(e.getMessage());
            return;
        } catch(IOException e) {
            //No se puede leer el fichero
            System.out.println("Error, no se puede leer el fichero");
            return;
        }

        System.out.println("X = " + datos.getX());
        System.out.println("Y = " + datos.getY());
        System.out.println("Coste Borrado = " + datos.getCosteBorrado());
        System.out.println("Coste Inserción = " + datos.getCosteInsercion());
        System.out.println("Coste Sustitución = " + datos.getCosteSustitucion());
        System.out.println("Coste Intercambio= " + datos.getCosteIntercambio());

        if(salida != null){
            File salidaFile = new File(salida);
            if(salidaFile.exists()){
                System.out.println("Error: el fichero ya existe");
                return;
            } try {
            out = new PrintStream(salidaFile);
            } catch (FileNotFoundException e) {
                System.out.println("No se puede crear el fichero");
                return;
            }
        } 
        RamificacionPoda rp = new RamificacionPoda(datos);
        Nodo solucion = rp.resolver();
        out.println(solucion.getCostes());

        if(out != System.out){
            out.close();
        }
    }
}
