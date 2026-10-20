package es.upm.fi.pdl.grupo17.analizador_lexico;

public class Token {
    private String tipoToken;
    private Object atributo;
    private int linea;
    private int columna;

    public Token(String tipoToken, Object atributo, int linea, int columna) {
        this.tipoToken = tipoToken;
        this.atributo = atributo;
        this.linea = linea;
        this.columna = columna;
    }

    public String getTipoToken() {
        return tipoToken;
    }
    
public String getAtributo() {
    if(atributo == null){
        return "-";
    }else{
    return  atributo.toString();
    }
}

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }


    @Override 
    public String toString() {
    String valor;
    if(atributo==null) {
        valor ="";
    }else if (tipoToken.equals(Lista_tokens.cteCadena)) {
        valor = "\"" + atributo.toString() + "\"";
    }else {
        valor = atributo.toString();
    }
    return "<" + tipoToken + "," + valor + ">" + "\n"; //saltamos la linea para el sigueinte token
    }
}


