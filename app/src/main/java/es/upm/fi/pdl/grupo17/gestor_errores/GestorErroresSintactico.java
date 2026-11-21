package es.upm.fi.pdl.grupo17.gestor_errores;

public class GestorErroresSintactico {

    // Se lanza cuando hay un error sintactico, para parar el analisis
    public static class ErrorSintacticoException extends RuntimeException {
    }
    
    private static int numErroresSintacticos = 0;

    public static void errores_sintactico(int codigo, String encontrado, int linea, int columna) {
        String mensaje;
        switch (codigo) {
            case 1:  mensaje = "Token inesperado."; break;
            case 2:  mensaje = "Inicio de sentencia no válido."; break;
            case 3:  mensaje = "Sentencia simple no válida. Se esperaba id, echo, prompt o return."; break;
            case 4:  mensaje = "Tras un identificador se esperaba '=' o '('."; break;
            case 5:  mensaje = "Después de 'return' se esperaba una expresión o ';'."; break;
            case 6:  mensaje = "Argumentos de llamada a función no válidos."; break;
            case 7:  mensaje = "Tras un argumento se esperaba ',' o ')'."; break;
            case 8:  mensaje = "Expresión no válida. Se esperaba un identificador, una constante o '('."; break;
            case 9:  mensaje = "Tipo no válido. Los tipos son string, int, boolean y float."; break;
            case 10: mensaje = "Token no esperado después de una expresión."; break;
            case 11: mensaje = "Contenido inesperado después del fin del programa."; break;
            case 12: mensaje = "Parámetros de función no válidos. Se esperaba 'id tipo', 'void' o ')'."; break;
            case 13: mensaje = "Tras un parámetro se esperaba ',' o ')'."; break;
            case 14: mensaje = "Sentencia no válida dentro del cuerpo."; break;
            case 15: mensaje = "Condición no válida. Se esperaba un identificador o '('."; break;
            case 16: mensaje = "Condición no válida. Tras un operando se esperaba '&&' o ')'."; break;
            case 17: mensaje = "Operando no válido en la condición. Se esperaba un identificador o '('."; break;
            case 18: mensaje = "Tipo de retorno no válido. Se esperaba void, string, int, boolean o float."; break;
            default: mensaje = "Error sintáctico desconocido.";
        }
        numErroresSintacticos++;
        System.err.println("Error sintáctico " + codigo + " en la línea " + linea
                + ", columna " + columna + ": " + mensaje + " Se encontró: " + encontrado);
    }

    public static int getNumErroresSintacticos() {
        return numErroresSintacticos;
    }
}
