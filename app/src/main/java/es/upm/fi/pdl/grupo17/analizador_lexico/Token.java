package es.upm.fi.pdl.grupo17.analizador_lexico;

public class Token {
    private String codigo;
    private String atributo;

    public Token(String codigo, String atributo) {
        this.codigo = codigo;
        this.atributo = atributo;
    }

    public String getCodigo() {
        return codigo;
    }
    
public String getAtributo() {
        return atributo;
    }
}
