package es.upm.fi.pdl.grupo17.analizador_semantico;

public class Atributos {
    public final String tipo;       // tipoOK / tipoError
    public final String tipoRet;    // tipo devuelto por los return que contiene, o vacio
    public final String tipoValor;  // producto de los tipos de los parametros ("int x float"), o vacio

    public Atributos(String tipo) {
        this(tipo, Tipo.VACIO, Tipo.VACIO);
    }

    public Atributos(String tipo, String tipoRet) {
        this(tipo, tipoRet, Tipo.VACIO);
    }

    private Atributos(String tipo, String tipoRet, String tipoValor) {
        this.tipo = tipo;
        this.tipoRet = tipoRet;
        this.tipoValor = tipoValor;
    }

    public static Atributos params(String tipo, String tipoValor) {
        return new Atributos(tipo, Tipo.VACIO, tipoValor);
    }
}
