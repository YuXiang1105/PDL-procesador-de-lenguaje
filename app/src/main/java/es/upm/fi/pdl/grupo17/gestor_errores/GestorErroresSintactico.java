package es.upm.fi.pdl.grupo17.gestor_errores;

/** Se lanza al detectar un error sintáctico. */
public class ErrorSintacticoException extends RuntimeException {
    private final int codigo;

    public ErrorSintacticoException(int codigo) {
        super("Error sintáctico " + codigo);
        this.codigo = codigo;
    }

    public int getCodigo() { return codigo; }
}
