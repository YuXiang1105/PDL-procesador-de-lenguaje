package es.upm.fi.pdl.grupo17.analizador_sintactico;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
import es.upm.fi.pdl.grupo17.analizador_lexico.Token;

public class Funciones {
    
    public int Funcion(Token tokenActual) {
        if (tokenActual.getTipoToken().equals(Lista_tokens.EOF)) {
            return 1;
        } else  if (tokenActual.getTipoToken().equals(Lista_tokens.EOF)) {
            return 3;
        }
     return -1; // no deberia llegar aqui   
    }
}
