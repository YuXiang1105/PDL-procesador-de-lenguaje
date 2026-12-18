package es.upm.fi.pdl.grupo17.gestor_errores;

public class GestorErroresSintactico {

    public static class ErrorSintacticoException extends RuntimeException {
    }

    private static int numErroresSintacticos = 0;

    public static void errores_sintactico(int codigo, String encontrado, String esperadoToken, int linea, int columna) {
        String mensaje;
        switch (codigo) {
            case 1:
                mensaje = "Se esperaba '" + esperadoToken + "', encontrado '" + encontrado + "'";
                break;
            case 2:
                mensaje = "Se esperaba id, echo, prompt, return, if, let, do, function o EOF, encontrado '" + encontrado + "'";
                break;
            case 3:
                mensaje = "Se esperaba id, echo, prompt, return o if, encontrado '" + encontrado + "'";
                break;
            case 4:
                mensaje = "Se esperaba '=', '|=' o '(', encontrado '" + encontrado + "'";
                break;
            case 5:
                mensaje = "Se esperaba una expresión o ';', encontrado '" + encontrado + "'";
                break;
            case 6:
                mensaje = "Se esperaba una expresión o ')', encontrado '" + encontrado + "'";
                break;
            case 7:
                mensaje = "Se esperaba ',' o ')', encontrado '" + encontrado + "'";
                break;
            case 8:
                mensaje = "Se esperaba id, constante o '(', encontrado '" + encontrado + "'";
                break;
            case 9:
                mensaje = "Se esperaba string, int, boolean o float, encontrado '" + encontrado + "'";
                break;
            case 10:
                mensaje = "Se esperaba un operador o fin de expresión, encontrado '" + encontrado + "'";
                break;
            case 11:
                mensaje = "Se esperaba fin de fichero (EOF), encontrado '" + encontrado + "'";
                break;
            case 12:
                mensaje = "Se esperaba id, void o ')', encontrado '" + encontrado + "'";
                break;
            case 13:
                mensaje = "Se esperaba ',' o ')', encontrado '" + encontrado + "'";
                break;
            case 14:
                mensaje = "Se esperaba id, echo, prompt, return, if, let, do o '}', encontrado '" + encontrado + "'";
                break;
            case 15:
                mensaje = "Se esperaba id o '(', encontrado '" + encontrado + "'";
                break;
            case 16: // Sin uso en A_sint.java actual
                mensaje = "Se esperaba '&&' o ')', encontrado '" + encontrado + "'";
                break;
            case 17: // Sin uso en A_sint.java actual
                mensaje = "Se esperaba id o '(', encontrado '" + encontrado + "'";
                break;
            case 18:
                mensaje = "Se esperaba void, string, int, boolean o float, encontrado '" + encontrado + "'";
                break;
            case 19:
                mensaje = "Se esperaba '(' expresión ')', encontrado '" + encontrado + "'";
                break;
            default:
                mensaje = "Error sintáctico desconocido: código " + codigo;
                break;
        }
        numErroresSintacticos++;
        System.err.println("Error sintáctico " + codigo + " en la línea " + linea + ", columna " + columna + ": " + mensaje);
    }

    public static int getNumErroresSintacticos() {
        return numErroresSintacticos;
    }
}
