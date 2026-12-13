package es.upm.fi.pdl.grupo17.analizador_semantico;

// Usamos una unica clase para pasar los atributos sin crear una clase distinta 
// por cada no terminal (cuando no hay return dejamos tipoRet en vacio).

public class Atributos {
    public final String tipo;       // tipoOK o tipoError def en el lenguaj
    public final String tipoRet;    // tipo devuelto por los return que contiene, o vacio


    public Atributos(String tipo) {
        this(tipo, Tipo.VACIO);
    }
   public Atributos(String tipo, String tipoRet) {
        this.tipo = tipo;
        this.tipoRet = tipoRet;

    }

}
