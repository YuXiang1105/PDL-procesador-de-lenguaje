package es.upm.fi.pdl.grupo17.analizador_semantico;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Tipo {
    public static final String ENTERO  = "entero";        
    public static final String REAL    = "real";          
    public static final String LOGICO  = "l\u00f3gico";   
    public static final String CADENA  = "cadena";        
    public static final String FUNCION = "funci\u00f3n";  
    public static final String VOID    = "void";          
    public static final String VACIO   = "vacio";         
    public static final String OK      = "tipo_ok";       
    public static final String ERROR   = "tipo_error";    

    private static final String SEP = " x ";              

    private Tipo() {}

    public static boolean esNumerico(String t) {
        return ENTERO.equals(t) || REAL.equals(t);
    }

    /** {int, float, string} de la memoria: lo que admiten echo y prompt. */
    public static boolean esEntradaSalida(String t) {
        return esNumerico(t) || CADENA.equals(t);
    }

    /** tipoOK solo si los dos lo son (S -> SentSimple S, S -> Func S, ...). */
    public static String ambosOk(String a, String b) {
        return (OK.equals(a) && OK.equals(b)) ? OK : ERROR;
    }

    /** t x resto  (si el resto es vacio, solo t). */
    public static String producto(String t, String resto) {
        return VACIO.equals(resto) ? t : t + SEP + resto;
    }

    /** Parte un producto "entero x real" en sus tipos (para guardarlo en la TS). */
    public static List<String> separar(String producto) {
        if (producto == null || VACIO.equals(producto) || ERROR.equals(producto)) return Collections.emptyList();
        return Arrays.asList(producto.split(SEP));
    }

    /** Operacion inversa de separar: lista de tipos de la TS -> producto (vacio si no hay ninguno). */
    public static String juntar(String[] tipos) {
        if (tipos == null || tipos.length == 0) return VACIO;
        return String.join(SEP, tipos);
    }

    /** Tipo.tamaño de la memoria. */
    public static int ancho(String t) {
        switch (t) {
            case CADENA: return 16;
            case ENTERO: return 4;
            case LOGICO: return 1;
            case REAL:   return 8;
            default:     return 0;
        }
    }
}
