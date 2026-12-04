package es.upm.fi.pdl.grupo17.analizador_sintactico.first_follow;

import java.util.Set;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
    
//Clase para los firsts necesarios para la gramatica, estos son sacados del comprobador ll1 otorgado en la pagina
//de documentacion de draco (te los da en el output)
public class First {
        /*SE CALCULA LOS FIRST DE TODOS, ABSOLUTAMENTE TODOS LOS PRIMEROS DE CADA REGLA A EXCEPCION DE S
    Y SIMBOLOS TERMINALES
    */

    //ACLARACION DEL NOMBRE, LA BARRA BAJA ESTA INCLUIDO EN EL NOMBRE DE LA NO TERMINAL

public static final Set<String> SFIRST() {
    return Set.of(Lista_tokens.IF,Lista_tokens.DO, Lista_tokens.ECHO, Lista_tokens.EOF, Lista_tokens.FUNCTION, Lista_tokens.id, Lista_tokens.LET, Lista_tokens.PROMPT, Lista_tokens.RETURN);
}

public static final Set<String> SENTSIMPLEFIRST() {
    return Set.of(Lista_tokens.ECHO, Lista_tokens.id, Lista_tokens.PROMPT, Lista_tokens.RETURN, Lista_tokens.IF);
}

public static final Set<String> SENTSIMPLEIDFIRST() {
    return Set.of(Lista_tokens.parentesisA, Lista_tokens.igual);
}



public static final Set<String> EXPRFIRST() {
    return Set.of(Lista_tokens.parentesisA,Lista_tokens.cteCadena, Lista_tokens.cteFloat, Lista_tokens.cteInt, Lista_tokens.id);
}

public static final Set<String> EXASIGNLOGICOFIRST(){
    return Set.of(Lista_tokens.parentesisA,Lista_tokens.cteCadena, Lista_tokens.cteFloat, Lista_tokens.cteInt, Lista_tokens.id);
}



public static final Set<String> EXANDFIRST(){
    return Set.of(Lista_tokens.parentesisA, Lista_tokens.cteCadena, Lista_tokens.cteFloat, Lista_tokens.cteInt, Lista_tokens.id);
}



public static final Set<String> EXMAYORFIRST() {
    return Set.of(Lista_tokens.parentesisA, Lista_tokens.cteCadena, Lista_tokens.cteFloat, Lista_tokens.cteInt, Lista_tokens.id);
}


public static final Set<String> EXMENOSFIRST() {
    return Set.of(Lista_tokens.parentesisA, Lista_tokens.cteCadena, Lista_tokens.cteFloat, Lista_tokens.cteInt, Lista_tokens.id);
}



public static final Set<String> EXFINALFIRST() {
    return Set.of(Lista_tokens.parentesisA, Lista_tokens.cteCadena,Lista_tokens.cteFloat, Lista_tokens.cteInt, Lista_tokens.id);
}



public static final Set<String> DECLARACIONFIRST() {
    return Set.of(Lista_tokens.LET);
}

public static final Set<String> SENTCOMPFIRST() {
    return Set.of(Lista_tokens.DO);
}

public static final Set<String> CONDICIONFIRST() {
    return Set.of(Lista_tokens.parentesisA, Lista_tokens.id);
}


public static final Set<String> OPERANDOLOGFIRST() {
    return Set.of(Lista_tokens.parentesisA, Lista_tokens.id);
}

public static final Set<String> FUNCFIRST() {
    return Set.of(Lista_tokens.FUNCTION);
}
public static final Set<String> TIPOFIRST() {
    return Set.of(Lista_tokens.BOOLEAN,Lista_tokens.REAL,Lista_tokens.INT, Lista_tokens.STRING);
}
//AQUI EMPIEZAN LOS QUE TIENEN SON LANDA, LUEGO SE 

public static final Set<String> CUERPOFIRST() {
    return Set.of(Lista_tokens.IF,Lista_tokens.DO,Lista_tokens.ECHO, Lista_tokens.id, Lista_tokens.LET,Lista_tokens.PROMPT,Lista_tokens.RETURN, "lambda");
}
    
    
    public static final Set<String> SENTSIMPLE_FIRST() {
    return Set.of(Lista_tokens.parentesisA,Lista_tokens.cteCadena, Lista_tokens.cteFloat, Lista_tokens.cteInt,Lista_tokens.id, "lambda");
}

public static final Set<String> ATRIBLLAMADAFUNCIONFIRST() {
    return Set.of(Lista_tokens.parentesisA,Lista_tokens.cteCadena, Lista_tokens.cteFloat, Lista_tokens.cteInt, Lista_tokens.id, "lambda");
}

public static final Set<String> RESTOATRIBLLAMADAFUNCIONFIRST() {
    return Set.of(Lista_tokens.coma,"lambda");
}

public static final Set<String> EXASIGNLOGICO_FIRST(){
    return Set.of(Lista_tokens.asignLogico, "lambda");
}

public static final Set<String> EXAND_FIRST(){
    return Set.of(Lista_tokens.and, "lambda");
}

public static final Set<String> ATRIBDECLARACIONFUNCIONFIRST() {
    return Set.of(Lista_tokens.id,"lambda");
}

public static final Set<String> RESTOATRIBDECLARACIONFUNCIONFIRST() {
    return Set.of(Lista_tokens.coma,"lambda");
}

public static final Set<String> EXMAYOR_FIRST() {
    return Set.of(Lista_tokens.mayor, "lambda");
}


public static final Set<String> EXMENOS_FIRST() {
    return Set.of(Lista_tokens.resta, "lambda");
}

public static final Set<String> EXFINAL_FIRST() {
    return Set.of(Lista_tokens.parentesisA,"lambda");
}

public static final Set<String> RESTOCONDICIONFIRST() {
    return Set.of(Lista_tokens.and,"lambda");
}

}