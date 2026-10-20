package es.upm.fi.pdl.grupo17.analizador_lexico;

public class Lista_tokens {
    //Hemos tenido en cuenta la posibilidad de usar una clase enum, pero hemos decidido hacerlo asi porque se integra mejor
    // a nuestro codigo
    public static final String BOOLEAN  = "boolean";
    public static final String DO  = "do";
    public static final String ECHO  = "echo";
    public static final String REAL  = "float";
    public static final String FUNCTION = "function";
    public static final String INT = "int";
    public static final String LET  = "let";
    public static final String PROMPT  = "prompt";
    public static final String RETURN  = "return";
    public static final String STRING  = "string";
    public static final String VOID  = "void";
    public static final String WHILE  = "while";
    public static final String CTEFLOAT  = "cteFloat";
    public static final String CTEINT  = "cteInt";
    public static final String CTECADENA  = "cteCadena";
    public static final String ID = "id";
    public static final String IGUAL  = "igual";
    public static final String ASIGNLOGICO  = "asignLogico";
    public static final String COMA  = "coma";
    public static final String PUNTOCOMA  = "puntoComa";
    public static final String PARENTESISA = "parentesisA";
    public static final String PARENTESISC  = "parentesisC";
    public static final String LLAVEA  = "llaveA";
    public static final String LLAVEC  = "llaveC";
    public static final String RESTA  = "resta";
    public static final String AND  = "and";
    public static final String MAYOR  = "mayor";
    public static final String EOF  = "EOF";


    public static String[] getPalabrasReservadas(){
        String[] res = {BOOLEAN, DO, ECHO, REAL, FUNCTION, INT, LET, PROMPT, RETURN, STRING, VOID, WHILE};
        return res;
    }
}
