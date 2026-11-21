package es.upm.fi.pdl.grupo17.gestor_errores;

public class GestorErroresLexico {

    private static int numErroresLexicos = 0;

    public static void errores_lexico(int codigo, int linea, int columna) {
        errores_lexico(codigo, linea, columna, -1);
    }
    public static void errores_lexico(int codigo, int linea, int columna, int car) {
        String mensaje;
        switch (codigo) {
            case 1:  mensaje = "Número real mal formado. Después del punto decimal debe haber al menos un dígito (por ejemplo 3.0 o 0.78). No son válidos 78. ni .378."; break;
            case 2:  mensaje = "Número entero fuera de rango. Los enteros se representan con 16 bits, por lo que el valor máximo permitido es 32767."; break;
            case 3:  mensaje = "Número real fuera de rango. Los reales se representan con 32 bits, por lo que el valor máximo permitido es 117549436.0."; break;
            case 4:  mensaje = "Cadena sin cerrar. Se abrió una comilla simple (') pero no se encontró la comilla de cierre antes del final de la línea o del fichero."; break;
            case 5:  mensaje = "Operador lógico incompleto. Se encontró un único '&'. El operador 'y lógico' se escribe con dos símbolos seguidos: &&."; break;
            case 6:  mensaje = "Operador de asignación incompleto. Se encontró '|' sin '=' a continuación. La asignación con 'o lógico' se escribe |= (los dos símbolos seguidos)."; break;
            case 7:  mensaje = "Comentario de línea incompleto. Se encontró un único '/'. Los comentarios empiezan con '//'."; break;
            case 8:  mensaje = "Fin de fichero inesperado. El fichero terminó antes del salto de línea que cierra el comentario de línea."; break;
            case 9:  mensaje = "Carácter no reconocido. No pertenece al alfabeto del lenguaje y no puede formar ningún token." + (car >= 0 ? " Se encontró: '" + (char) car + "'" : ""); break;
            case 10: mensaje = "Cadena demasiado larga. Una cadena puede tener como máximo 64 caracteres."; break;
            default: mensaje = "Error léxico desconocido (código " + codigo + ")";
        }
        numErroresLexicos++;
        System.err.println("Error léxico " + codigo + " en la línea " + linea + ", columna " + columna + ": " + mensaje);
    }
    public static int getNumErroresLexicos() { 
      return numErroresLexicos; 
    }
}
