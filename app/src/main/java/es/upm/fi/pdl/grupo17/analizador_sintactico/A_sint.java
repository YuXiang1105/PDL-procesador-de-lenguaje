package es.upm.fi.pdl.grupo17.analizador_sintactico;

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
            if(sigToken == null){
                throw new NullTokenException();
            }
            s();
            if (!sigToken.getTipoToken().equals(Lista_tokens.EOF)) {
                return false; // TODO, se debe lanzar un error
            } else {
                return true;
            }
        } catch (NullTokenException e) {
            return false; // error lexico, ya se ha impreso en el lexico
        }
    }

    private void escribir(int regla) throws IOException {
        parse.write((" " + regla).getBytes());
    }

    private void equiparar(String t) throws IOException, NullTokenException {
        if (sigToken == null) {
            // caso de error lexico, no se imprime nada
            throw new NullTokenException();
        }

        if (sigToken.getTipoToken().equals(t)) {
            sigToken = analizadorLexico.sacarToken();

        } else {
            // TODO, lanzar error sintactico, el token actual no es el esperado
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
            func(sigToken);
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
        }

    }

    public void func(Token tokenActual) {
        // TODO
    }

    public void atribDeclaracionFuncion(Token tokenActual) {
        // TODO
    }

    public void restoAtribDeclaracionFuncion(Token tokenActual) {
        // TODO
    }

    public void cuerpo(Token tokenActual) {
        // TODO
    }

    public void sentComp() {
        // TODO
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
        }
    }

    public void tipo() {
        // TODO
    }

    public void declaracion() {
        // TODO
    }

    public void expr() {
        // TODO
    }

    public void exAsignLogico() {
        // TODO
    }

    public void exAsignLogico_() {
        // TODO
    }

    public void exAnd() {
        // TODO
    }

    public void exMayor() {
        // TODO
    }

    public void exMayor_() {
        // TODO
    }

    public void exMenos() {
        // TODO
    }

    public void exMenos_() {
        // TODO
    }

    public void exFinal() {
        // TODO
    }

    public void exFinal_() {
        // TODO
    }
}