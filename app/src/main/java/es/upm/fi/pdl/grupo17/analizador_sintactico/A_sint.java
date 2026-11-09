package es.upm.fi.pdl.grupo17.analizador_sintactico;

import java.io.FileOutputStream;

import es.upm.fi.pdl.grupo17.analizador_lexico.A_lex;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
import es.upm.fi.pdl.grupo17.analizador_lexico.Token;

public class A_sint {
    //El archivo donde se escribira la estructura
    private FileOutputStream parse;
    private Token tokenActual;
    private String tipoToken;
    private A_lex analizadorLexico;

    private boolean correcto;

    
    public A_sint(FileOutputStream parse, A_lex analizadorLexico) {
        this.parse = parse;
        this.analizadorLexico = analizadorLexico;
        correcto = true; //true por defecto, si hay error se pone a false por el gestor de errores
    }
    //Representa las reglas con S, las demas estan en las otras clases
    //La excepcion se gestiona en el main, como en el a_lexico
    //Retorna true si no hay errores, false si hay errores
    
    //Retorna true si no hay errores, false si hay errores
    public boolean analizar() throws Exception {
        tokenActual = analizadorLexico.sacarToken();
         S(tokenActual);


        return correcto; //Si sale de la funcion, no hay errores
    }

    /*
    Retorna Integer y no int porque si hay error devuelve null e imprime por el gestor de errores, 
    si no hay error devuelve el numero de la regla que ha ejecutado
    */
    private Integer S(Token tokenActual) {
                if (tokenActual.getTipoToken().equals(Lista_tokens.EOF)) {
            return 1;
        } else  if (tokenActual.getTipoToken().equals(Lista_tokens.EOF)) {
            return 3;
        }
     return -1; // no deberia llegar aqui   
    }
   
}