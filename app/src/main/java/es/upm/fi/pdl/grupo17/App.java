package es.upm.fi.pdl.grupo17;  
import java.io.IOException;
import java.io.FileOutputStream;

public class App {
    public static void main(String[] args) {
        //Se lee el archivo de entrada 
        try {
            String archivo = IO.leerArchivo(args[0]);
            System.out.println("EL INPUT ES:" + archivo); //TODO quitar luego, es para debuggear


        /*Se crean los archivos de salida
        Nota FileOutputStream trunca el archivo(como en C, el O_TRUC de la funcion open)
        Es decir, pone el archivo vacio si ya existe el viejo
        */
        FileOutputStream tokens = new FileOutputStream("tokens.txt");
        FileOutputStream simbolos = new FileOutputStream("simbolos.txt");
        FileOutputStream parse = new FileOutputStream("parse.txt");
        FileOutputStream errores = new FileOutputStream("errores.txt");

        String prueba = "aaaaa"; //TODO quitar luego, es para debuggear x2
        tokens.write(prueba.getBytes());



        tokens.close();
        simbolos.close();
        parse.close();
        errores.close();
    } catch (IOException e) {
            System.out.println("Error IO"+e.getMessage());
        }
    }
}
