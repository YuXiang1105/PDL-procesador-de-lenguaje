package es.upm.fi.pdl.grupo17.gestor_errores;

//NOTA: Los errores semanticos NO paran el analisis: se informan y se sigue con tipo_error.
 
public class GestorErroresSemantico {
    private static int numErrores = 0;

    public static void error(int linea, String mensaje) {
        numErrores++;
        System.err.println("Error semántico en la línea " + linea + ": " + mensaje);
    }

    public static boolean hayErrores() {
        return numErrores > 0;
    }

    public static int getNumErrores() {
        return numErrores;
    }

    public static void reiniciar() {
        numErrores = 0;
    }
}
