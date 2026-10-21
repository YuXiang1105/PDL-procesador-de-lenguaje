package es.upm.fi.pdl.grupo17;  
import java.io.IOException;
import java.io.FileOutputStream;
import es.upm.fi.pdl.grupo17.analizador_lexico.*;
import es.upm.fi.pdl.grupo17.tabla_simbolos.TSMain;

public class App {

        //LEER IMPORTANTE

        /*NOTA 1 Tomar nota al progrmaar, la tabla de simbolos esta declarada 
        como clase estatic en TSMain para que se pueda acceder directamente desde cualquier parte
        y no crear otra instancia o modificarla accidentalmente, ya que segun la teoria, la propia tabla de simbolos
        es un recurso accessible desde tanto el a.lex, el a.sem y el a.sint.
        */

        /*Nota 2, se ha creado un gestor del propio gestor de la tabla de simbolos, la clase TSMain
        que evita el codigo repetido y facilita la creacion de las tablas de simbolos y su modificacion, 
        se puede seguir usando el propio gestor, pero se ha creado este para una mejor lectura de codigo 
        y como dije antes, codigo duplicado
         */
        
        //El resto de informacion esta en TSMain
    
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
        FileOutputStream parse = new FileOutputStream("parse.txt");
        FileOutputStream errores = new FileOutputStream("errores.txt");

        A_lex analizadorLexico = new A_lex();
        analizadorLexico.iniciarALEX(archivo);

        Token tokenRes = analizadorLexico.sacarToken();




    //este while saca 1 token por iteracion, la logica esta en analizadorLexico.sacarToken();
    while (tokenRes != null) { 
        //por la documentacion, se escriben bytes, pasamos a bytes
        tokens.write(tokenRes.toString().getBytes());
        //escribimos el EOF y despues salimos del while
        if (tokenRes.getTipoToken().equals(Lista_tokens.EOF)) {
            break;
        }
        tokenRes = analizadorLexico.sacarToken();
    }

        //escribimor en el output final y cerramos las tablas
        TSMain.cerrarYEscribirEnOutput();

        tokens.close();
        parse.close();
        errores.close();
    } catch (IOException e) {
            System.out.println("Error IO"+e.getMessage());
        }
    }
}
