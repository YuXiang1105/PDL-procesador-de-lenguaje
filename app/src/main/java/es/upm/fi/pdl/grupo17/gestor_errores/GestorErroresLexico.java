package es.upm.fi.pdl.grupo17.gestor_errores;

public class GestorErroresLexico {
    private static int numErroresLexicos = 0;

    public static void errores_lexico(int codigo, int linea, int columna) {
        errores_lexico(codigo, linea, columna, -1);
    }

    public static void errores_lexico(int codigo, int linea, int columna, int car) {
        String mensaje;
        switch (codigo) {
            case 1:
                mensaje = "Constante real mal formada: se esperaba un dígito después de '.'";
                break;
            case 2:
                mensaje = "Constante entera fuera de rango: valor máximo 32767";
                break;
            case 3:
                mensaje = "Constante real fuera de rango: valor máximo 117549436.0";
                break;
            case 4:
                mensaje = "Cadena sin cerrar: se esperaba ''' antes del fin de línea o de fichero";
                break;
            case 5:
                mensaje = "Operador incompleto: se esperaba '&' después de '&'";
                break;
            case 6:
                mensaje = "Operador incompleto: se esperaba '=' después de '|'";
                break;
            case 7:
                mensaje = "Comentario incompleto: se esperaba '/' después de '/'";
                break;
            case 8:
                mensaje = "Comentario sin terminar: fin de fichero antes del salto de línea";
                break;
            case 9:
                if (car >= 0) {
                    mensaje = "Carácter no válido: '" + (char) car + "'";
                } else {
                    mensaje = "Carácter no válido";
                }
                break;
            case 10:
                mensaje = "Cadena demasiado larga: longitud máxima 64 caracteres";
                break;
            default:
                mensaje = "Error léxico desconocido: código " + codigo;
                break;
        }
        numErroresLexicos++;
        System.err.println("Error léxico " + codigo + " en la línea " + linea + ", columna " + columna + ": " + mensaje);
    }

    public static int getNumErroresLexicos() {
        return numErroresLexicos;
    }
}
