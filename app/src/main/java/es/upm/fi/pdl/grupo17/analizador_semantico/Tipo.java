package es.upm.fi.pdl.grupo17.analizador_semantico;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Tipo {
    // Hemos valorado usar un enum para los tipos, pero como la libreria de la TS recibe y devuelve
    // directamente Strings, usar constantes nos ahorra estar convirtiendo tipos todo el rato.
    public static final String ENTERO = "entero";
    public static final String REAL = "real";
    public static final String LOGICO = "lógico";
    public static final String CADENA = "cadena";
    public static final String FUNCION = "función";
    public static final String VOID = "void";
    public static final String VACIO = "vacio";
    public static final String OK = "tipo_ok";
    public static final String ERROR = "tipo_error";

    private static final String SEP = " x ";

    public static boolean esNumerico(String t) {
        return t.equals(ENTERO) || t.equals(REAL);
    }

    public static boolean esEntradaSalida(String t) {
        return esNumerico(t) || t.equals(CADENA);
    }

    public static String ambosOk(String a, String b) {
        if (a.equals(OK) && b.equals(OK)) {
            return OK;
        }
        return ERROR;
    }

    public static String producto(String t, String resto) {
        if (resto.equals(VACIO)) {
            return t;
        }
        return t + SEP + resto;
    }

    public static List<String> separar(String producto) {
        if (producto == null || producto.equals(VACIO) || producto.equals(ERROR)) {
            return new ArrayList<>();
        }
        return Arrays.asList(producto.split(SEP));
    }

    public static String juntar(String[] tipos) {
        if (tipos == null || tipos.length == 0) {
            return VACIO;
        }
        return String.join(SEP, tipos);
    }

    public static int ancho(String t) {
        switch (t) {
            case ENTERO:
                return 1;
            case REAL:
                return 2;
            case LOGICO:
                return 1;
            case CADENA:
                return 64;
            default:
                return 0;
            }
        }
    }
}
