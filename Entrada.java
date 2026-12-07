import java.io.*;

public class Entrada {
    private String X = null;
    private String Y = null;
    private int cb;
    private int ci;
    private int cs;
    private int cc;

    public Entrada(String nombre) throws IOException{
        try(BufferedReader br = new BufferedReader(new FileReader(nombre))) {
            this.X = br.readLine();
                if(X==null){
                    throw new IllegalArgumentException("Error: el fichero está vacío");
                } else {
                    //br.readLine() avanza solo
                    this.Y = br.readLine();
                    if (Y == null){
                        throw new IllegalArgumentException("Error: solo hay una palabra en el fichero");
                    }
                }
            //Ahora los costes me vienen como texto, tengo que parsearlos a int
            this.cb = leerCoste(br, "borrado");
            this.ci = leerCoste(br, "insercion");
            this.cs = leerCoste(br, "sustitucion");
            this.cc = leerCoste(br, "intercambio");
        }
    }

    //hago un metodo auxiliar para no repetir 4 veces el parseo de costes
    private int leerCoste(BufferedReader br, String etiqueta) throws IOException{
        String linea = br.readLine();
        if (linea == null){
            throw new IllegalArgumentException("Falta el coste de: " + etiqueta);
        }
        int coste;
        try{
            coste = Integer.parseInt(linea.trim());
        } catch (NumberFormatException e){
            throw new IllegalArgumentException("El coste de: " + etiqueta + " no es un numero");
        }

        if(coste < 0 ){
            throw new IllegalArgumentException("El coste de: " + etiqueta +  " no puede ser negativo");
        }
        return coste;
        }
    


    public int getCosteBorrado(){
        return cb;
    }

    public int getCosteInsercion(){
        return ci;
    }

    public int getCosteSustitucion(){
        return cs;
    }

    public int getCosteIntercambio(){
        return cc;
    }

    public String getX(){
        return X;
    }

    public String getY(){
        return Y;
    }
}

