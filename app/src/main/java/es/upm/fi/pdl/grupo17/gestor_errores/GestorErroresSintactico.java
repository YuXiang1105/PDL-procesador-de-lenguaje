package es.upm.fi.pdl.grupo17.gestor_errores;

public class GestorErroresSintactico {

    public static class ErrorSintacticoException extends RuntimeException {
    }

    private static int numErroresSintacticos = 0;

    public static void errores_sintactico(int codigo, String encontrado, int linea, int columna) {
        String esperado = null;
        switch (codigo) {
            case 1:
                esperado = "el token correspondiente";
                break;
            case 2:
                esperado = "id, echo, prompt, return, if, let, do, function o EOF";
                break;
            case 3:
                esperado = "id, echo, prompt, return o if";
                break;
            case 4:
                esperado = "'=' o '('";
                break;
            case 5:
                esperado = "una expresion o ';'";
                break;
            case 6:
                esperado = "una expresion o ')'";
                break;
            case 7:
                esperado = "',' o ')'";
                break;
            case 8:
                esperado = "id, constante o '('";
                break;
            case 9:
                esperado = "string, int, boolean o float";
                break;
            case 10:
                esperado = "un operador o fin de expresion";
                break;
            case 11:
                esperado = "fin de fichero (EOF)";
                break;
            case 12:
                esperado = "id, void o ')'";
                break;
            case 13:
                esperado = "',' o ')'";
                break;
            case 14:
                esperado = "id, echo, prompt, return, if, let, do o '}'";
                break;
            case 15:
                esperado = "id o '('";
                break;
            case 16:
                esperado = "'&&' o ')'";
                break;
            case 17:
                esperado = "id o '('";
                break;
            case 18:
                esperado = "void, string, int, boolean o float";
                break;
            case 19:
                esperado = "'(' condicion ')'";
                break;
            default:
                break;
        }

        numErroresSintacticos++;
        if (esperado != null) {
            System.err.println("Error sintactico (linea " + linea + ", columna " + columna + "): se esperaba "
                    + esperado + ", encontrado '" + encontrado + "'");
        } else {
            System.err.println("Error sintactico (linea " + linea + ", columna " + columna
                    + "): token inesperado '" + encontrado + "' (codigo " + codigo + ")");
        }
    }

    public static int getNumErroresSintacticos() {
        return numErroresSintacticos;
    }
}
