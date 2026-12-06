package es.upm.fi.pdl.grupo17.analizador_semantico;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Tipo {
    public static final String ENTERO  = "int";
    public static final String REAL    = "float";
    public static final String LOGICO  = "boolean";
    public static final String CADENA  = "string";
    public static final String VOID    = "void";       // tipo de retorno de una funcion void (TipoRetorno -> void)
    public static final String VACIO   = "vacio";      // lista vacia de parametros/argumentos, "sin return", "sin sufijo"
    public static final String FUNCION = "funcion";    // tipo que figura en la TS para una funcion
    public static final String OK      = "tipo_ok";    // tipoOK de la memoria
    public static final String ERROR   = "tipo_error"; // tipoError de la memoria

    private static final String SEP = " x ";           

    private Tipo() {}

    public static boolean esNumerico(String t) {
        return ENTERO.equals(t) || REAL.equals(t);
    }

    /** {int, float, string}: lo que admiten echo y prompt. */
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

    /** Parte un producto "int x float" en sus tipos (para volcar la TS). */
    public static List<String> separar(String producto) {
        if (producto == null || VACIO.equals(producto) || ERROR.equals(producto)) return Collections.emptyList();
        return Arrays.asList(producto.split(SEP));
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
