package es.upm.fi.pdl.grupo17.gestor_errores;

public class GestorErroresSintactico {

    // Se lanza cuando hay un error sintactico, para parar el analisis
    public static class ErrorSintacticoException extends RuntimeException {
    }

    private static int numErroresSintacticos = 0;

    public static void errores_sintactico(int codigo, String encontrado, int linea, int columna) {
        String mensaje;
        switch (codigo) {
            case 1:  mensaje = "Token inesperado: no coincide con el token esperado"; break;
            case 2:  mensaje = "Inicio de sentencia no válido: se esperaba id, echo, prompt, return, let, do o function"; break;
            case 3:  mensaje = "Sentencia simple no válida: se esperaba id, echo, prompt o return"; break;
            case 4:  mensaje = "Sentencia con identificador no válida: se esperaba '=' o '('"; break;
            case 5:  mensaje = "Retorno no válido: se esperaba una expresión o ';'"; break;
            case 6:  mensaje = "Argumentos de llamada no válidos: se esperaba una expresión o ')'"; break;
            case 7:  mensaje = "Lista de argumentos no válida: se esperaba ',' o ')'"; break;
            case 8:  mensaje = "Expresión no válida: se esperaba id, constante o '('"; break;
            case 9:  mensaje = "Tipo no válido: se esperaba string, int, boolean o float"; break;
            case 10: mensaje = "Fin de expresión no válido: token no esperado después de la expresión"; break;
            case 11: mensaje = "Fin de programa no válido: contenido después del fin de fichero"; break;
            case 12: mensaje = "Parámetros de función no válidos: se esperaba id tipo, 'void' o ')'"; break;
            case 13: mensaje = "Lista de parámetros no válida: se esperaba ',' o ')'"; break;
            case 14: mensaje = "Sentencia de cuerpo no válida: se esperaba id, echo, prompt, return, let, do o '}'"; break;
            case 15: mensaje = "Condición no válida: se esperaba id o '('"; break;
            case 16: mensaje = "Condición incompleta: se esperaba '&&' o ')' después de un operando"; break;
            case 17: mensaje = "Operando de condición no válido: se esperaba id o '('"; break;
            case 18: mensaje = "Tipo de retorno no válido: se esperaba void, string, int, boolean o float"; break;
            case 19: mensaje = "Estructura de if no válida: se esperaba '(' condición ')'"; break;
            default: mensaje = "Error sintáctico desconocido: código " + codigo;
        }
        numErroresSintacticos++;
        System.err.println("Error sintáctico " + codigo + " (línea " + linea + ", columna " + columna + "): "
                + mensaje + ". Token encontrado: " + encontrado);
    }

    public static int getNumErroresSintacticos() {
        return numErroresSintacticos;
    }
}
