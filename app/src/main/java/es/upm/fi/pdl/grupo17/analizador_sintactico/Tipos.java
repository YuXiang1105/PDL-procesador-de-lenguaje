package es.upm.fi.pdl.grupo17.analizador_sintactico;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
import es.upm.fi.pdl.grupo17.analizador_lexico.Token;
public class Tipos {
    public int Tipo(Token tokenActual) {
        if (tokenActual.getTipoToken() == Lista_tokens.STRING) {
            return 54;
        }else if(tokenActual.getTipoToken() == Lista_tokens.INT) {
            return 55;
        }else if(tokenActual.getTipoToken() == Lista_tokens.BOOLEAN) {
            return 56;
        }else if(tokenActual.getTipoToken() == Lista_tokens.cteFloat) {
            return 57;
        }else{
            //TODO lanzar error gestor erroes
            return -1; 
        }
    }
}
