package es.upm.fi.pdl.grupo17.analizador_lexico;

public class Lista_tokens {
    public static final String BOOLEAN  = "BOOLEAN";
    public static final String DO  = "DO";
    public static final String ECHO  = "ECHO";
    public static final String REAL  = "REAL";
    public static final String FUNCTION = "FUNCTION";
    public static final String INT = "INT";
    public static final String LET  = "LET";
    public static final String PROMPT  = "PROMPT";
    public static final String RETURN  = "RETURN";
    public static final String STRING  = "STRING";
    public static final String VOID  = "VOID";
    public static final String WHILE  = "WHILE";
    public static final String CTEFLOAT  = "CTEFLOAT";
    public static final String CTEINT  = "CTEINT";
    public static final String CTECADENA  = "CTECADENA";
    public static final String ID = "ID";
    public static final String IGUAL  = "IGUAL";
    public static final String ASIGNLOGICO  = "ASIGNLOGICO";
    public static final String COMA  = "COMA";
    public static final String PUNTOCOMA  = "PUNTOCOMA";
    public static final String PARENTESISA = "PARENTESISA";
    public static final String PARENTESISC  = "PARENTESISC";
    public static final String LLAVEA  = "LLAVEA";
    public static final String LLAVEC  = "LLAVEC";
    public static final String RESTA  = "RESTA";
    public static final String AND  = "AND";
    public static final String MAYOR  = "MAYOR";
    public static final String EOF  = "EOF";

    public static String[] getPalabrasReservadas(){
        String[] res = {BOOLEAN, DO, ECHO, REAL, FUNCTION, INT, LET, PROMPT, RETURN, STRING, VOID, WHILE};
        return res;
    }
}
