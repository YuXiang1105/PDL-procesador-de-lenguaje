package es.upm.fi.pdl.grupo17.analizador_sintactico;
import es.upm.fi.pdl.grupo17.gestor_errores.GestorErroresSintactico;
import es.upm.fi.pdl.grupo17.gestor_errores.GestorErroresSintactico.ErrorSintacticoException;

import java.io.FileOutputStream;
import java.io.IOException;

import es.upm.fi.pdl.grupo17.analizador_lexico.A_lex;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
import es.upm.fi.pdl.grupo17.analizador_lexico.Token;
import es.upm.fi.pdl.grupo17.analizador_semantico.A_sem;
import es.upm.fi.pdl.grupo17.analizador_semantico.Atributos;
import es.upm.fi.pdl.grupo17.analizador_semantico.Tipo;
import es.upm.fi.pdl.grupo17.analizador_semantico.excepcion_semantica.ErrorSemanticoException;
import es.upm.fi.pdl.grupo17.analizador_sintactico.Excepciones_semanticas.NullTokenException;
import es.upm.fi.pdl.grupo17.analizador_sintactico.first_follow.*;

/*
Idea que se tiene que tener en cuenta: el a.lex ya gestiona sus propios errores, la idea es que si detecta null en algun
momento, el error es lexico, el sintactico para y no imprime nada, devolviendo false si 
el error lo devuelve el sintatico, imprime el error correspondiente (debe estar en el gestor de errores) y devolver false
*/

public class A_sint {
    private FileOutputStream parse; //El archivo donde se escribira la estructura
    private Token sigToken;
    private A_lex analizadorLexico;
    private A_sem sem;

    public A_sint(FileOutputStream parse, A_lex analizadorLexico) {
        this.parse = parse;
        this.analizadorLexico = analizadorLexico;
        this.sem = new A_sem();
        analizadorLexico.setSemantico(sem);
    }
    //Representa las reglas con S, las demas estan en las otras clases
    //La excepcion se gestiona en el main, como en el a_lexico

    //Retorna true si no hay errores, false si hay errores
    public boolean analizar() throws IOException, NullTokenException {
        sigToken = analizadorLexico.sacarToken();
        try {
            if (sigToken == null) {
                throw new NullTokenException();
            }
            String tipoS = s();
            if (!sigToken.getTipoToken().equals(Lista_tokens.EOF)) {
                errorSintactico(11);
            }
            return tipoS.equals(Tipo.OK) && !sem.hayErrores();
        } catch (NullTokenException e) {
            return false;// error lexico, ya impreso
        } catch (ErrorSintacticoException e) {
            return false;// error sintactico, ya impreso
        }catch (ErrorSemanticoException e) {
            return false;// error semantico, ya impreso
        }
    }

    private void escribir(int regla) throws IOException {
        parse.write((" " + regla).getBytes());
    }

    private void errorSintactico(int codigo) {
        errorSintactico(codigo, null);
    }

    //Imprime el error y para el analisis
    private void errorSintactico(int codigo, String esperado) {
        String tipoToken = "";
        int linea;
        int columna;
        if (sigToken != null) {
            tipoToken = sigToken.getTipoToken();
            linea = sigToken.getLinea();
            columna = sigToken.getColumna();
        } else {
            linea = analizadorLexico.getLinea();
            columna = analizadorLexico.getColumna();
        }
        GestorErroresSintactico.errores_sintactico(codigo, tipoToken, esperado, linea, columna);
        throw new ErrorSintacticoException();
    }

    private int posId(Token t) {
        try {
            return Integer.parseInt(t.getAtributo());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    //Linea del token actual (el lexico ya puede haber avanzado a la siguiente)
    private int lineaActual() {
        return sigToken.getLinea();
    }

    private void equiparar(String t) throws IOException, NullTokenException {
        if (sigToken == null) {
            throw new NullTokenException();
        }
        if (sigToken.getTipoToken().equals(t)) {
            sigToken = analizadorLexico.sacarToken();
            if (sigToken == null) {
                throw new NullTokenException(); //error lexico en el siguiente token
            }
        } else {
            errorSintactico(1, t);
        }
    }

    private String s() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.EOF)) {
            escribir(1);
            //no llamamos a equiparar, no hay mas tokens
            return Tipo.OK;
        } else if (First_Follow.SENTSIMPLEFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(2);
            Atributos a = sentSimple();
            return Tipo.ambosOk(a.tipo, s());
        } else if (First_Follow.FUNCFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(3);
            String f = func();
            return Tipo.ambosOk(f, s());
        } else if (First_Follow.SENTCOMPFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(4);
            Atributos a = sentComp();
            return Tipo.ambosOk(a.tipo, s());
        } else if (First_Follow.DECLARACIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(5);
            String d = declaracion();
            return Tipo.ambosOk(d, s());
        } else {
            errorSintactico(2);
            return Tipo.ERROR;
        }
    }

    public String func() throws IOException, NullTokenException {
        escribir(40);
        sem.setZonaDecl(true); //antes de equiparar para que el lexico meta el id
        equiparar(Lista_tokens.FUNCTION);
        int pos = posId(sigToken);
        int linea = lineaActual();
        equiparar(Lista_tokens.id);
        sem.crearTSL();
        String retorno = tipoRetorno();
        sem.setTipoRetornoActual(retorno);
        equiparar(Lista_tokens.parentesisA);
        String params = atribDeclaracionFuncion();
        sem.setZonaDecl(false);
        equiparar(Lista_tokens.parentesisC);
        if (!params.equals(Tipo.ERROR)) {
            sem.anadirTipoFuncion(pos, params, retorno, linea);
        }
        equiparar(Lista_tokens.llaveA);
        Atributos cuerpo = cuerpo();
        //cerramos TSL antes de equiparar '}' para no leer el siguiente token en local
        String tipoFunc = sem.finalizarFuncion(pos, params, cuerpo, retorno, linea);
        equiparar(Lista_tokens.llaveC);
        return tipoFunc;
    }

    public String atribDeclaracionFuncion() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(42);
            int pos = posId(sigToken);
            int linea = lineaActual();
            equiparar(Lista_tokens.id);
            String t = tipo();
            String p = sem.parametro(pos, t, linea); //antes de la recursion
            String resto = restoAtribDeclaracionFuncion();
            return sem.atribLlamada(p, resto);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.VOID)) {
            escribir(55);
            equiparar(Lista_tokens.VOID);
            return Tipo.VACIO;
        } else if (Follows.ATRIBDECLARACIONFUNCIONFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(41);
            return Tipo.VACIO;
        } else {
            errorSintactico(12);
            return Tipo.ERROR;
        }
    }

    public String restoAtribDeclaracionFuncion() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.coma)) {
            escribir(44);
            equiparar(Lista_tokens.coma);
            int pos = posId(sigToken);
            int linea = lineaActual();
            equiparar(Lista_tokens.id);
            String t = tipo();
            String p = sem.parametro(pos, t, linea); //antes de la recursion
            String resto = restoAtribDeclaracionFuncion();
            return sem.atribLlamada(p, resto);
        } else if (Follows.RESTOATRIBDECLARACIONFUNCIONFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(43);
            return Tipo.VACIO;
        } else {
            errorSintactico(13);
            return Tipo.ERROR;
        }
    }

    public Atributos cuerpo() throws IOException, NullTokenException {
        int linea = lineaActual();
        if (First_Follow.SENTSIMPLEFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(45);
            Atributos s1 = sentSimple();
            Atributos c1 = cuerpo();
            return sem.cuerpo(s1, c1, linea);
        } else if (First_Follow.SENTCOMPFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(46);
            Atributos s1 = sentComp();
            Atributos c1 = cuerpo();
            return sem.cuerpo(s1, c1, linea);
        } else if (First_Follow.DECLARACIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(47);
            String d = declaracion();
            Atributos c1 = cuerpo();
            return sem.cuerpoDecl(d, c1);
        } else if (Follows.CUERPOFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(48);
            return new Atributos(Tipo.OK, Tipo.VACIO);
        } else {
            errorSintactico(14);
            return new Atributos(Tipo.ERROR);
        }
    }

    public Atributos sentSimple() throws IOException, NullTokenException {
        Atributos res = new Atributos(Tipo.ERROR);
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(6);
            int pos = posId(sigToken);
            int linea = lineaActual();
            equiparar(Lista_tokens.id);
            res = new Atributos(sentSimpleID(pos, linea));
        } else if (sigToken.getTipoToken().equals(Lista_tokens.ECHO)) {
            escribir(7);
            equiparar(Lista_tokens.ECHO);
            int linea = lineaActual();
            String e = expr();
            equiparar(Lista_tokens.puntoComa);
            res = new Atributos(sem.echo(e, linea));
        } else if (sigToken.getTipoToken().equals(Lista_tokens.PROMPT)) {
            escribir(8);
            equiparar(Lista_tokens.PROMPT);
            int linea = lineaActual();
            String p = promptArg();
            equiparar(Lista_tokens.puntoComa);
            res = new Atributos(sem.prompt(p, linea));
        } else if (sigToken.getTipoToken().equals(Lista_tokens.RETURN)) {
            escribir(9);
            int linea = lineaActual();
            equiparar(Lista_tokens.RETURN);
            Atributos r = sentSimple_();
            equiparar(Lista_tokens.puntoComa);
            res = sem.sentReturn(r, linea);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.IF)) {
            escribir(58);
            equiparar(Lista_tokens.IF);
            //El error sintactico era diferente para el caso 17, lo he hecho asi justo para el if
            if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
                equiparar(Lista_tokens.parentesisA);
                if (First_Follow.EXPRFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
                    int linea = lineaActual();
                    String e = expr();
                    if (sigToken.getTipoToken().equals(Lista_tokens.parentesisC)) {
                        equiparar(Lista_tokens.parentesisC);
                        Atributos s1 = sentSimple();
                        res = sem.sentIf(e, s1, linea);
                    } else {
                        errorSintactico(17);
                    }
                } else {
                    errorSintactico(17);
                }
            } else {
                errorSintactico(17);
            }
        } else if (sigToken.getTipoToken().equals(Lista_tokens.puntoComa)) {
            escribir(60);
            equiparar(Lista_tokens.puntoComa);
            res = new Atributos(Tipo.OK, Tipo.VACIO);
        }else {//else del No termina total, no del "if"
            errorSintactico(3);
        }
        return res;
    }

  public String sentSimpleID(int pos, int linea) throws IOException, NullTokenException {
        String res = Tipo.ERROR;
        if (sigToken.getTipoToken().equals(Lista_tokens.igual)) {
            escribir(10);
            equiparar(Lista_tokens.igual);
            String e = expr();
            equiparar(Lista_tokens.puntoComa);
            res = sem.asignacion(pos, e, linea);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.asignLogico)) {
            escribir(59);
            equiparar(Lista_tokens.asignLogico);
            String e = expr();
            equiparar(Lista_tokens.puntoComa);
            res = sem.asignacionLogica(pos, e, linea);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(11);
            equiparar(Lista_tokens.parentesisA);
            String args = atribLlamadaFuncion();
            equiparar(Lista_tokens.parentesisC);
            equiparar(Lista_tokens.puntoComa);
            res = sem.llamadaSentencia(pos, args, linea);
        } else {
            errorSintactico(4);
        }
        return res;
    }

    public Atributos sentSimple_() throws IOException, NullTokenException{
        if (First_Follow.EXPRFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(12);
            String e = expr();
            return new Atributos(e, e);
        }else if(Follows.SENTSIMPLE_FOLLOW().contains(sigToken.getTipoToken())){
            escribir(13);
            return new Atributos(Tipo.OK, Tipo.VACIO);
        }else{
            errorSintactico(5);
            return new Atributos(Tipo.ERROR);
        }
    }

    public String promptArg() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(56);
            int pos = posId(sigToken);
            int linea = lineaActual();
            equiparar(Lista_tokens.id);
            return sem.buscaTipoTS(pos, linea);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(57);
            equiparar(Lista_tokens.parentesisA);
            String t = promptArg();
            equiparar(Lista_tokens.parentesisC);
            return t;
        } else {
            errorSintactico(15);
            return Tipo.ERROR;
        }
    }

    public String atribLlamadaFuncion() throws IOException, NullTokenException{
        if (First_Follow.EXPRFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(14);
            String e = expr();
            String resto = restoAtribLlamadaFuncion();
            return sem.atribLlamada(e, resto);
        }else if(Follows.ATRIBLLAMADAFUNCIONFOLLOW().contains(sigToken.getTipoToken())){
            escribir(15);
            return Tipo.VACIO;
        }else{
            errorSintactico(6);
            return Tipo.ERROR;
        }
    }

    public String restoAtribLlamadaFuncion() throws IOException, NullTokenException{
        if(sigToken.getTipoToken().equals(Lista_tokens.coma)){
            escribir(16);
            equiparar(Lista_tokens.coma);
            String e = expr();
            String resto = restoAtribLlamadaFuncion();
            return sem.atribLlamada(e, resto);
        }else if(Follows.RESTOATRIBLLAMADAFUNCIONFOLLOW().contains(sigToken.getTipoToken())){
            escribir(17);
            return Tipo.VACIO;
        }else{
            errorSintactico(7);
            return Tipo.ERROR;
        }
    }

    public String tipo() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.STRING)) {
            escribir(49);
            equiparar(Lista_tokens.STRING);
            return Tipo.CADENA;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.INT)) {
            escribir(50);
            equiparar(Lista_tokens.INT);
            return Tipo.ENTERO;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.BOOLEAN)) {
            escribir(51);
            equiparar(Lista_tokens.BOOLEAN);
            return Tipo.LOGICO;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.FLOAT)) {
            escribir(52);
            equiparar(Lista_tokens.FLOAT);
            return Tipo.REAL;
        } else {
            errorSintactico(9);
            return Tipo.ERROR;
        }
    }

    public String declaracion() throws IOException, NullTokenException {
        escribir(38);
        sem.setZonaDecl(true);
        equiparar(Lista_tokens.LET);
        int pos = posId(sigToken);
        int linea = lineaActual();
        equiparar(Lista_tokens.id);
        String t = tipo();
        sem.setZonaDecl(false);
        equiparar(Lista_tokens.puntoComa);
        return sem.declaracion(pos, t, linea);
    }

public String expr() throws IOException, NullTokenException {
    escribir(18);
    return exAsignLogico();
}

public String exAsignLogico() throws IOException, NullTokenException {
    escribir(19);
    int linea = lineaActual();
    String izq = exAnd();
    String resto = exAsignLogico_();
    return sem.exAsignLogico(izq, resto, linea);
}

public String exAsignLogico_() throws IOException, NullTokenException {
    if (sigToken.getTipoToken().equals(Lista_tokens.asignLogico)) {
        escribir(20);
        int linea = lineaActual();
        equiparar(Lista_tokens.asignLogico);
        String der = exAsignLogico();
        return sem.exAsignLogico_(der, linea);
    } else if (Follows.EXASIGNLOGICO_FOLLOW().contains(sigToken.getTipoToken())) {
        escribir(21);
        return Tipo.VACIO;
    } else {
        errorSintactico(10);
        return Tipo.ERROR;
    }
}
    public String exAnd() throws IOException, NullTokenException {
        escribir(22);
        int linea = lineaActual();
        String izq = exMayor();
        String resto = exAnd_();
        return sem.exAnd(izq, resto, linea);
    }

    public String exAnd_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.and)) {
            escribir(23);
            int linea = lineaActual();
            equiparar(Lista_tokens.and);
            String der = exMayor();
            String resto = exAnd_();
            return sem.exAnd_(der, resto, linea);
        } else if (Follows.EXAND_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(24); //lambda
            return Tipo.VACIO;
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public String exMayor() throws IOException, NullTokenException {
        escribir(25);
        int linea = lineaActual();
        String izq = exMenos();
        String resto = exMayor_();
        return sem.exMayor(izq, resto, linea);
    }

    public String exMayor_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.mayor)) {
            escribir(26);
            int linea = lineaActual();
            equiparar(Lista_tokens.mayor);
            String der = exMenos();
            String resto = exMayor_();
            return sem.exMayor_(der, resto, linea);
        } else if (Follows.EXMAYOR_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(27); //lambda
            return Tipo.VACIO;
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public String exMenos() throws IOException, NullTokenException {
        escribir(28);
        int linea = lineaActual();
        String izq = exFinal();
        String resto = exMenos_();
        return sem.exMenos(izq, resto, linea);
    }

    public String exMenos_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.resta)) {
            escribir(29);
            int linea = lineaActual();
            equiparar(Lista_tokens.resta);
            String der = exFinal();
            String resto = exMenos_();
            return sem.exMenos_(der, resto, linea);
        } else if (Follows.EXMENOS_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(30); //lambda
            return Tipo.VACIO;
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public String exFinal() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(31);
            int pos = posId(sigToken);
            int linea = lineaActual();
            equiparar(Lista_tokens.id);
            return exFinal_(pos, linea);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(32);
            equiparar(Lista_tokens.parentesisA);
            String e = expr();
            equiparar(Lista_tokens.parentesisC);
            return e;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.cteInt)) {
            escribir(33);
            equiparar(Lista_tokens.cteInt);
            return Tipo.ENTERO;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.cteFloat)) {
            escribir(34);
            equiparar(Lista_tokens.cteFloat);
            return Tipo.REAL;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.cteCadena)) {
            escribir(35);
            equiparar(Lista_tokens.cteCadena);
            return Tipo.CADENA;
        } else {
            errorSintactico(8);
            return Tipo.ERROR;
        }
    }

    public String exFinal_(int pos, int linea) throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(36);
            equiparar(Lista_tokens.parentesisA);
            String args = atribLlamadaFuncion();
            equiparar(Lista_tokens.parentesisC);
            return sem.llamada(pos, args, linea);
        } else if (Follows.EXFINAL_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(37); //lambda
            return sem.buscaTipoTS(pos, linea);
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public Atributos sentComp() throws IOException, NullTokenException {
        escribir(39);
        equiparar(Lista_tokens.DO);
        equiparar(Lista_tokens.llaveA);
        Atributos cuerpo = cuerpo();
        equiparar(Lista_tokens.llaveC);
        equiparar(Lista_tokens.WHILE);
        equiparar(Lista_tokens.parentesisA);
        int linea = lineaActual(); //linea de la condicion
        String cond = expr();
        equiparar(Lista_tokens.parentesisC);
        equiparar(Lista_tokens.puntoComa);
        return sem.sentComp(cuerpo, cond, linea);
    }

    public String tipoRetorno() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.VOID)) {
            escribir(54);
            equiparar(Lista_tokens.VOID);
            return Tipo.VOID;
        } else if (First_Follow.TIPOFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(53);
            return tipo();
        } else {
            errorSintactico(16);
            return Tipo.ERROR;
        }
    }
}
