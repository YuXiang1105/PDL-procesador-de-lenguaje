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
    public static final String IF = "if";        
    public static final String EOF  = "EOF";
    public static final String FLOAT  = "float";

    public static final String cteFloat  = "cteFloat";
    public static final String cteInt  = "cteInt";
    public static final String cteCadena  = "cteCadena";
    public static final String id = "id";
    public static final String igual  = "igual";
    public static final String asignLogico  = "asignLogico";
    public static final String coma  = "coma";
    public static final String puntoComa  = "puntoComa";
    public static final String parentesisA = "parentesisA";
    public static final String parentesisC  = "parentesisC";
    public static final String llaveA  = "llaveA";
    public static final String llaveC  = "llaveC";
    public static final String resta  = "resta";
    public static final String and  = "and";
    public static final String mayor  = "mayor";

    public static String[] getPalabrasReservadas(){
        String[] res = {BOOLEAN, DO, ECHO, REAL, FUNCTION, INT, LET, PROMPT, RETURN, STRING, VOID, WHILE, IF, FLOAT};
        return res;
    }
}
