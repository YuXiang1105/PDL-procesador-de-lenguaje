package es.upm.fi.pdl.grupo17.analizador_sintactico;
import es.upm.fi.pdl.grupo17.gestor_errores.GestorErroresSintactico;
import es.upm.fi.pdl.grupo17.gestor_errores.GestorErroresSintactico.ErrorSintacticoException;

import java.io.FileOutputStream;
import java.io.IOException;

import es.upm.fi.pdl.grupo17.analizador_lexico.A_lex;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
import es.upm.fi.pdl.grupo17.analizador_lexico.Token;
import es.upm.fi.pdl.grupo17.analizador_sintactico.Excepciones_semanticas.NullTokenException;
import es.upm.fi.pdl.grupo17.analizador_sintactico.first_follow.*;

/*
Idea que se tiene que tener en cuenta: el a.lex ya gestiona sus propios errores, la idea es que si detecta null en algun
momento, el error es lexico, el sintactico para y no imprime nada, devolviendo false si 
el error lo devuelve el sintatico, imprime el error correspondiente (debe estar en el gestor de errores) y devolver false
*/

public class A_sint {
    private FileOutputStream parse; // El archivo donde se escribira la estructura
    private Token sigToken;
    private A_lex analizadorLexico;

    public A_sint(FileOutputStream parse, A_lex analizadorLexico) {
        this.parse = parse;
        this.analizadorLexico = analizadorLexico;
    }
    // Representa las reglas con S, las demas estan en las otras clases
    // La excepcion se gestiona en el main, como en el a_lexico
    // Retorna true si no hay errores, false si hay errores

    // Retorna true si no hay errores, false si hay errores
    public boolean analizar() throws IOException, NullTokenException {
        sigToken = analizadorLexico.sacarToken();
        try {
            if (sigToken == null) {
                throw new NullTokenException();
            }
            s();
            if (!sigToken.getTipoToken().equals(Lista_tokens.EOF)) {
                errorSintactico(11);
            }
            return true;
        } catch (NullTokenException e) {
            return false; // error lexico, ya impreso
        } catch (ErrorSintacticoException e) {
            return false; // error sintactico, ya impreso
        }
    }

    private void escribir(int regla) throws IOException {
        parse.write((" " + regla).getBytes());
    }
    
    // Imprime el error y para el analisis
    private void errorSintactico(int codigo) {
        GestorErroresSintactico.errores_sintactico(codigo, sigToken.getTipoToken());
        throw new ErrorSintacticoException();
    }
    
    private void equiparar(String t) throws IOException, NullTokenException {
        if (sigToken == null) {
            throw new NullTokenException();
        }
        if (sigToken.getTipoToken().equals(t)) {
            sigToken = analizadorLexico.sacarToken();
            if (sigToken == null) {
                throw new NullTokenException(); // error lexico en el siguiente token
            }
        } else {
            errorSintactico(1);
        }
    }

    /*
     * Empieza el analisis sintactico, todas las funciones a partir de aqui son void
     * y son acorde a los no terminales de las reglas
     */
    private void s() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.EOF)) {
            escribir(1);
            // no llamamos a equiparar, no hay mas tokens
        } else if (First_Follow.SENTSIMPLEFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(2);
            sentSimple();
            s();
        } else if (First_Follow.FUNCFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(3);
            func();
            s();
        } else if (First_Follow.SENTCOMPFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(4);
            sentComp();
            s();
        } else if (First_Follow.DECLARACIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(5);
            declaracion();
            s();
        } else {
            // TODO, lanzar error sintactico, el token actual no es el esperado
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }

    }

    public void func() throws IOException, NullTokenException {
        escribir(45);
        equiparar(Lista_tokens.FUNCTION);
        equiparar(Lista_tokens.id);
        tipoRetorno();
        equiparar(Lista_tokens.parentesisA);
        atribDeclaracionFuncion();
        equiparar(Lista_tokens.parentesisC);
        equiparar(Lista_tokens.llaveA);
        cuerpo();
        equiparar(Lista_tokens.llaveC);
    }

    public void atribDeclaracionFuncion() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(47);
            equiparar(Lista_tokens.id);
            tipo();
            restoAtribDeclaracionFuncion();
        } else if (sigToken.getTipoToken().equals(Lista_tokens.VOID)) {
            escribir(46);
            equiparar(Lista_tokens.VOID);
        } else if (Follows.ATRIBDECLARACIONFUNCIONFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(46);
        } else {
            // TODO, lanzar error sintactico
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void restoAtribDeclaracionFuncion() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.coma)) {
            escribir(49);
            equiparar(Lista_tokens.coma);
            equiparar(Lista_tokens.id);
            tipo();
            restoAtribDeclaracionFuncion();
        } else if (Follows.RESTOATRIBDECLARACIONFUNCIONFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(48);
        } else {
            // TODO, lanzar error sintactico
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void cuerpo() throws IOException, NullTokenException {
        if (First_Follow.SENTSIMPLEFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(50);
            sentSimple();
            cuerpo();
        } else if (First_Follow.SENTCOMPFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(51);
            sentComp();
            cuerpo();
        } else if (First_Follow.DECLARACIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(52);
            declaracion();
            cuerpo();
        } else if (Follows.CUERPOFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(53);
        } else {
            // TODO, lanzar error sintactico
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }



    public void sentSimple() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(6);
            equiparar(Lista_tokens.id);
            sentSimpleID();
        } else if (sigToken.getTipoToken().equals(Lista_tokens.ECHO)) {
            escribir(7);
            equiparar(Lista_tokens.ECHO);
            expr();
            equiparar(Lista_tokens.puntoComa);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.PROMPT)) {
            escribir(8);
            equiparar(Lista_tokens.PROMPT);
            equiparar(Lista_tokens.id);
            equiparar(Lista_tokens.puntoComa);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.RETURN)) {
            escribir(9);
            equiparar(Lista_tokens.RETURN);
            sentSimple_();
            equiparar(Lista_tokens.puntoComa);
        } else {
            // TODO, lanzar error sintactico, el token actual no es el esperado
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void sentSimpleID() throws IOException, NullTokenException{
        if(sigToken.getTipoToken().equals(Lista_tokens.igual)) {
            escribir(10);
            equiparar(Lista_tokens.igual);
            expr();
            equiparar(Lista_tokens.puntoComa);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(11);
            equiparar(Lista_tokens.parentesisA);
            atribLlamadaFuncion();
            equiparar(Lista_tokens.parentesisC);
            equiparar(Lista_tokens.puntoComa);
        } else {
            // TODO, lanzar error sintactico, el token actual no es el esperado
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void sentSimple_() throws IOException, NullTokenException{
        if (First_Follow.EXPRFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(12);
            expr();
        }else if(Follows.SENTSIMPLE_FOLLOW().contains(sigToken.getTipoToken())){
            escribir(13);
        }else{
//TODO IGUAL, ERROR
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void atribLlamadaFuncion() throws IOException, NullTokenException{
                if (First_Follow.EXPRFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(14);
            expr();
            restoAtribLlamadaFuncion();
        }else if(Follows.ATRIBLLAMADAFUNCIONFOLLOW().contains(sigToken.getTipoToken())){
            escribir(15);
        }else{
//TODO IGUAL, ERROR
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void restoAtribLlamadaFuncion() throws IOException, NullTokenException{
        if(sigToken.getTipoToken().equals(Lista_tokens.coma)){
            escribir(16);
            equiparar(Lista_tokens.coma);
            expr();
            restoAtribLlamadaFuncion();
        }else if(Follows.RESTOATRIBLLAMADAFUNCIONFOLLOW().contains(sigToken.getTipoToken())){
            escribir(17);
        }else{
            //TODO
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void tipo() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.STRING)) {
            escribir(54);
            equiparar(Lista_tokens.STRING);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.INT)) {
            escribir(55);
            equiparar(Lista_tokens.INT);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.BOOLEAN)) {
            escribir(56);
            equiparar(Lista_tokens.BOOLEAN);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.FLOAT)) {
            escribir(57);
            equiparar(Lista_tokens.FLOAT);
        } else {
            // TODO, lanzar error sintactico, el token actual no es el esperado
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void declaracion() throws IOException, NullTokenException {
        escribir(38);
        equiparar(Lista_tokens.LET);
        equiparar(Lista_tokens.id);
        tipo();
        equiparar(Lista_tokens.puntoComa);
    }

    public void expr() throws IOException, NullTokenException {
        escribir(18);
        exAsignLogico();
    }

    public void exAsignLogico() throws IOException, NullTokenException {
        escribir(19);
        exAnd();
        exAsignLogico_();
    }

    public void exAsignLogico_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.asignLogico)) {
            escribir(20);
            equiparar(Lista_tokens.asignLogico);
            exAsignLogico(); // asocia por la derecha
        } else if (Follows.EXASIGNLOGICO_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(21); // lambda
        } else {
            // TODO, lanzar error sintactico, el token actual no es el esperado
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void exAnd() throws IOException, NullTokenException {
        escribir(22);
        exMayor();
        exAnd_();
    }

    public void exAnd_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.and)) {
            escribir(23);
            equiparar(Lista_tokens.and);
            exMayor();
            exAnd_();
        } else if (Follows.EXAND_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(24); // lambda
        } else {
            // TODO, lanzar error sintactico
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void exMayor() throws IOException, NullTokenException {
        escribir(25);
        exMenos();
        exMayor_();
    }

    public void exMayor_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.mayor)) {
            escribir(26);
            equiparar(Lista_tokens.mayor);
            exMenos();
            exMayor_();
        } else if (Follows.EXMAYOR_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(27); // lambda
        } else {
            // TODO
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void exMenos() throws IOException, NullTokenException {
        escribir(28);
        exFinal();
        exMenos_();
    }

    public void exMenos_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.resta)) {
            escribir(29);
            equiparar(Lista_tokens.resta);
            exFinal();
            exMenos_();
        } else if (Follows.EXMENOS_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(30); // lambda
        } else {
            // TODO
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void exFinal() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(31);
            equiparar(Lista_tokens.id);
            exFinal_();
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(32);
            equiparar(Lista_tokens.parentesisA);
            expr();
            equiparar(Lista_tokens.parentesisC);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.cteInt)) {
            escribir(33);
            equiparar(Lista_tokens.cteInt);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.cteFloat)) {
            escribir(34);
            equiparar(Lista_tokens.cteFloat);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.cteCadena)) {
            escribir(35);
            equiparar(Lista_tokens.cteCadena);
        } else {
            // TODO
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

    public void exFinal_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(36);
            equiparar(Lista_tokens.parentesisA);
            atribLlamadaFuncion();
            equiparar(Lista_tokens.parentesisC);
        } else if (Follows.EXFINAL_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(37); // lambda
        } else {
            // TODO
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
    }

public void sentComp() throws IOException, NullTokenException {
    escribir(39);
    equiparar(Lista_tokens.DO);
    equiparar(Lista_tokens.llaveA);
    cuerpo();
    equiparar(Lista_tokens.llaveC);
    equiparar(Lista_tokens.WHILE);
    equiparar(Lista_tokens.parentesisA);
    if (First_Follow.CONDICIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
        escribir(40);
        operandoLog();
        restoCondicion();
    } else {
        // TODO, lanzar error sintactico
    System.err.println("Token inesperado: " + sigToken.getTipoToken());
    }
    equiparar(Lista_tokens.parentesisC);
    equiparar(Lista_tokens.puntoComa);
}

public void restoCondicion() throws IOException, NullTokenException {
    if (sigToken.getTipoToken().equals(Lista_tokens.and)) {
        escribir(41);
        equiparar(Lista_tokens.and);
        operandoLog();
        restoCondicion();
    } else if (Follows.RESTOCONDICIONFOLLOW().contains(sigToken.getTipoToken())) {
        escribir(42); // lambda
    } else {
        // TODO
        System.err.println("Token inesperado: " + sigToken.getTipoToken());
    }
}

public void operandoLog() throws IOException, NullTokenException {
    if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
        escribir(43);
        equiparar(Lista_tokens.id);
    } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
        escribir(44);
        equiparar(Lista_tokens.parentesisA);
        if (First_Follow.CONDICIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(40);
            operandoLog();
            restoCondicion();
        } else {
            // TODO,
            System.err.println("Token inesperado: " + sigToken.getTipoToken());
        }
        equiparar(Lista_tokens.parentesisC);
    } else {
        // TODO
        System.err.println("Token inesperado: " + sigToken.getTipoToken());
    }
}

public void tipoRetorno() throws IOException, NullTokenException {
    if (sigToken.getTipoToken().equals(Lista_tokens.VOID)) {
        escribir(59);
        equiparar(Lista_tokens.VOID);
    } else if (First_Follow.TIPOFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
        escribir(58);
        tipo();
    } else {
        // TODO, lanzar error sintactico
         System.err.println("Token inesperado: " + sigToken.getTipoToken());
    }
}
}
