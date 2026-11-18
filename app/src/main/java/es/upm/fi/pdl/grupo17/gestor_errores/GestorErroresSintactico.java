package es.upm.fi.pdl.grupo17.gestor_errores;

import java.util.Set;
import java.util.TreeSet;

public class GestorErroresSintactico {

    private static int numErroresSintacticos = 0;

    public static void errores_sintactico(int codigo, String encontrado, Set<String> esperados) {
        String mensaje;
        switch (codigo) {
            case 1:  mensaje = "Token inesperado."; break;
            case 2:  mensaje = "Inicio de sentencia no válido."; break;
            case 3:  mensaje = "Sentencia simple no válida."; break;
            case 4:  mensaje = "Tras un identificador se esperaba '=' (asignación) o '(' (llamada a función)."; break;
            case 5:  mensaje = "Después de 'return' se esperaba una expresión o ';'."; break;
            case 6:  mensaje = "Argumentos de llamada a función no válidos."; break;
            case 7:  mensaje = "Argumento no válido tras ',' en la llamada a función."; break;
            case 8:  mensaje = "Expresión no válida. Se esperaba un identificador, una constante o '('."; break;
            case 9:  mensaje = "Tipo no válido. Los tipos son string, int, boolean y float."; break;
            case 10: mensaje = "Token no esperado después de una expresión."; break;
            case 11: mensaje = "Contenido inesperado después del fin del programa."; break;
            default: mensaje = "Error sintáctico desconocido (código " + codigo + ")";
        }
        numErroresSintacticos++;
        System.err.println("Error sintáctico " + codigo + ": " + mensaje
                + " Se encontró '" + encontrado + "'"
                + (esperados != null && !esperados.isEmpty()
                    ? ", se esperaba uno de: " + new TreeSet<>(esperados) : "") + ".");
    }

    public static int getNumErroresSintacticos() { return numErroresSintacticos; }
}
