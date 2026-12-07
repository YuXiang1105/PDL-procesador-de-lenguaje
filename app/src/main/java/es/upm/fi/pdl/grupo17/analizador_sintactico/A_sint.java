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
import es.upm.fi.pdl.grupo17.analizador_sintactico.Excepciones_semanticas.NullTokenException;
import es.upm.fi.pdl.grupo17.analizador_sintactico.first_follow.*;

/*
Idea que se tiene que tener en cuenta: el a.lex ya gestiona sus propios errores, la idea es que si detecta null en algun
momento, el error es lexico, el sintactico para y no imprime nada, devolviendo false si 
el error lo devuelve el sintatico, imprime el error correspondiente (debe estar en el gestor de errores) y devolver false

SEMANTICO: va integrado en este mismo recorrido (esquema de traduccion de la memoria).
Todo lo nuevo esta marcado con "// SEM". Cada metodo devuelve el atributo sintetizado de su no terminal:
 - un String con el tipo (Expr, Tipo, Condicion, AtribLlamadaFuncion, Declaracion, Func, S...)
 - un Atributos cuando hay mas de uno: (tipo, tipoRet) en SentSimple/SentComp/Cuerpo,
   (tipo, tipoValor) en AtribDeclaracionFuncion.
Los atributos heredados de la memoria (SentSimpleId.pos, ExFinal'.pos) son parametros.
*/

public class A_sint {
    private FileOutputStream parse; // El archivo donde se escribira la estructura
    private Token sigToken;
    private A_lex analizadorLexico;
    private final A_sem sem; // SEM

    // SEM: ficheroTS es el fichero donde la libreria de TS escribe las tablas
    public A_sint(FileOutputStream parse, A_lex analizadorLexico, String ficheroTS) {
        this.parse = parse;
        this.analizadorLexico = analizadorLexico;
        this.sem = new A_sem(ficheroTS);              // SEM: S' -> {TSG := CreaTabla(); ...}
        analizadorLexico.setSemantico(sem);           // SEM: el lexico inserta los ids en la TS a traves de A_sem
    }
    // Representa las reglas con S, las demas estan en las otras clases
    // La excepcion se gestiona en el main, como en el a_lexico

    // Retorna true si no hay errores (lexicos, sintacticos ni semanticos), false si hay errores
    public boolean analizar() throws IOException, NullTokenException {
        sigToken = analizadorLexico.sacarToken();
        try {
            if (sigToken == null) {
                throw new NullTokenException();
            }
            String tipoS = s();                                     // SEM
            if (!sigToken.getTipoToken().equals(Lista_tokens.EOF)) {
                errorSintactico(11);
            }
            sem.destruirTSG();                                      // SEM: S' -> S {DestruirTS(TSG)}
            return Tipo.OK.equals(tipoS) && !sem.hayErrores();      // SEM (antes: return true)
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
        GestorErroresSintactico.errores_sintactico(
                codigo, sigToken.getTipoToken(),
                analizadorLexico.getLinea(), analizadorLexico.getColumna());
        throw new ErrorSintacticoException();
    }

    // SEM: posicion en la TS de un token id (la "id.pos" de la memoria). Token.getAtributo() la devuelve como
    // texto; si el token no es un id (error sintactico que se detecta justo despues) devuelve 0.
    private int posId(Token t) {
        try {
            return Integer.parseInt(t.getAtributo());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // SEM: linea del token que se esta mirando (para los mensajes de error semantico)
    private int lineaActual() {
        return analizadorLexico.getLinea();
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
     * Empieza el analisis sintactico, las funciones a partir de aqui son acorde a los
     * no terminales de las reglas
     */
    private String s() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.EOF)) {
            escribir(1);
            // no llamamos a equiparar, no hay mas tokens
            return Tipo.OK;                                         // SEM: S.tipo := tipoOK
        } else if (First_Follow.SENTSIMPLEFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(2);
            Atributos a = sentSimple();                             // SEM: fuera de funcion no se mira tipoRet
            return Tipo.ambosOk(a.tipo, s());                       // SEM
        } else if (First_Follow.FUNCFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(3);
            String f = func();                                      // SEM
            return Tipo.ambosOk(f, s());                            // SEM
        } else if (First_Follow.SENTCOMPFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(4);
            Atributos a = sentComp();                               // SEM
            return Tipo.ambosOk(a.tipo, s());                       // SEM
        } else if (First_Follow.DECLARACIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(5);
            String d = declaracion();                               // SEM
            return Tipo.ambosOk(d, s());                            // SEM
        } else {
            errorSintactico(2);
            return Tipo.ERROR;
        }

    }

    // ---------------------------------------------------------------- funciones

    public String func() throws IOException, NullTokenException {
        escribir(45);
        sem.setZonaDecl(true);                                      // SEM: {zona_decl := true}, ANTES de equiparar: ese equiparar lee el id
        equiparar(Lista_tokens.FUNCTION);
        int pos = posId(sigToken);                                  // SEM
        int linea = lineaActual();                                  // SEM
        equiparar(Lista_tokens.id);
        sem.crearTSL();                                             // SEM: {TSL := CreaTabla(); desplL := 0}
        String retorno = tipoRetorno();                             // SEM
        equiparar(Lista_tokens.parentesisA);
        Atributos params = atribDeclaracionFuncion();               // SEM
        sem.setZonaDecl(false);                                     // SEM: {zona_decl := false}
        equiparar(Lista_tokens.parentesisC);
        sem.anadirTipoFuncion(pos, params.tipoValor, retorno, linea); // SEM: {AñadeTipo(id.pos, params -> retorno)}
        equiparar(Lista_tokens.llaveA);
        Atributos cuerpo = cuerpo();                                // SEM
        // SEM: se comprueba y se libera la TSL ANTES de equiparar('}'): ese equiparar lee el token siguiente,
        // que ya esta fuera de la funcion
        String tipoFunc = sem.finalizarFuncion(pos, params, cuerpo, retorno, linea);
        equiparar(Lista_tokens.llaveC);
        return tipoFunc;
    }

    public Atributos atribDeclaracionFuncion() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(47);
            int pos = posId(sigToken);                                  // SEM
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.id);
            String t = tipo();                                      // SEM
            Atributos resto = restoAtribDeclaracionFuncion();       // SEM
            return sem.parametro(pos, t, resto, linea);           // SEM: inserta en TSL
        } else if (sigToken.getTipoToken().equals(Lista_tokens.VOID)) {
            escribir(60);                                           // SEM: antes escribia 46 (ver nota)
            equiparar(Lista_tokens.VOID);
            return Atributos.params(Tipo.OK, Tipo.VACIO);           // SEM
        } else if (Follows.ATRIBDECLARACIONFUNCIONFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(46);
            return Atributos.params(Tipo.OK, Tipo.VACIO);           // SEM
        } else {
            errorSintactico(12);
            return Atributos.params(Tipo.ERROR, Tipo.VACIO);
        }
    }

    public Atributos restoAtribDeclaracionFuncion() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.coma)) {
            escribir(49);
            equiparar(Lista_tokens.coma);
            int pos = posId(sigToken);                                  // SEM
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.id);
            String t = tipo();                                      // SEM
            Atributos resto = restoAtribDeclaracionFuncion();       // SEM
            return sem.parametro(pos, t, resto, linea);           // SEM
        } else if (Follows.RESTOATRIBDECLARACIONFUNCIONFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(48);
            return Atributos.params(Tipo.OK, Tipo.VACIO);           // SEM
        } else {
            errorSintactico(13);
            return Atributos.params(Tipo.ERROR, Tipo.VACIO);
        }
    }

    public Atributos cuerpo() throws IOException, NullTokenException {
        int linea = lineaActual();                                  // SEM
        if (First_Follow.SENTSIMPLEFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(50);
            Atributos s1 = sentSimple();
            Atributos c1 = cuerpo();
            return sem.cuerpo(s1, c1, linea);                       // SEM
        } else if (First_Follow.SENTCOMPFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(51);
            Atributos s1 = sentComp();
            Atributos c1 = cuerpo();
            return sem.cuerpo(s1, c1, linea);                       // SEM
        } else if (First_Follow.DECLARACIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(52);
            String d = declaracion();
            Atributos c1 = cuerpo();
            return sem.cuerpoDecl(d, c1);                           // SEM
        } else if (Follows.CUERPOFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(53);
            return new Atributos(Tipo.OK, Tipo.VACIO);              // SEM: Cuerpo -> lambda {tipo := tipoOK; tipoRet := vacio}
        } else {
            errorSintactico(14);
            return new Atributos(Tipo.ERROR);
        }
    }

    // ---------------------------------------------------------------- sentencias simples

    public Atributos sentSimple() throws IOException, NullTokenException {
        Atributos res = new Atributos(Tipo.ERROR);                  // SEM: se sobreescribe en cada rama
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(6);
            int pos = posId(sigToken);                                  // SEM
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.id);
            res = new Atributos(sentSimpleID(pos, linea));           // SEM: SentSimpleId.pos = id.pos; tipoRet = vacio
        } else if (sigToken.getTipoToken().equals(Lista_tokens.ECHO)) {
            escribir(7);
            equiparar(Lista_tokens.ECHO);
            int linea = lineaActual();                              // SEM
            String e = expr();                                      // SEM
            equiparar(Lista_tokens.puntoComa);
            res = new Atributos(sem.echo(e, linea));                // SEM
        } else if (sigToken.getTipoToken().equals(Lista_tokens.PROMPT)) {
            escribir(8);
            equiparar(Lista_tokens.PROMPT);
            int linea = lineaActual();                              // SEM
            String p = promptArg();                                 // SEM: ahora es PromptArg, no Expr
            equiparar(Lista_tokens.puntoComa);
            res = new Atributos(sem.prompt(p, linea));              // SEM
        } else if (sigToken.getTipoToken().equals(Lista_tokens.RETURN)) {
            escribir(9);
            equiparar(Lista_tokens.RETURN);
            Atributos r = sentSimple_();                            // SEM
            equiparar(Lista_tokens.puntoComa);
            res = sem.sentReturn(r);                                // SEM
        } else if (sigToken.getTipoToken().equals(Lista_tokens.IF)) {
            escribir(63);
            equiparar(Lista_tokens.IF);
            //El error sintactico era diferente para el caso 19, lo he echo asi just para el if
            if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
                equiparar(Lista_tokens.parentesisA);
                if (First_Follow.EXPRFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
                    int linea = lineaActual();                      // SEM
                    String e = expr();                              // SEM
                    if (sigToken.getTipoToken().equals(Lista_tokens.parentesisC)) {
                        equiparar(Lista_tokens.parentesisC);
                        Atributos s1 = sentSimple();                // SEM
                        res = sem.sentIf(e, s1, linea);             // SEM
                    } else {
                        errorSintactico(19);
                    }
                } else {
                    errorSintactico(19);
                }
            } else {
                errorSintactico(19);
            }

        }else {//else del No termina total, no del "if"
            errorSintactico(3);
        }
        return res;
    }

    public String sentSimpleID(int pos, int linea) throws IOException, NullTokenException{
        String res = Tipo.ERROR;                                    // SEM
        if(sigToken.getTipoToken().equals(Lista_tokens.igual)) {
            escribir(10);
            equiparar(Lista_tokens.igual);
            String e = expr();                                      // SEM
            equiparar(Lista_tokens.puntoComa);
            res = sem.asignacion(pos, e, linea);                     // SEM
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(11);
            equiparar(Lista_tokens.parentesisA);
            String args = atribLlamadaFuncion();                    // SEM
            equiparar(Lista_tokens.parentesisC);
            equiparar(Lista_tokens.puntoComa);
            res = sem.llamadaSentencia(pos, args, linea);            // SEM
        } else {
            errorSintactico(4);
        }
        return res;
    }

    // SEM: SentSimple' -> (tipo, tipoRet)
    public Atributos sentSimple_() throws IOException, NullTokenException{
        if (First_Follow.EXPRFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(12);
            String e = expr();
            return new Atributos(e, e);                             // SEM: tipo := Expr.tipo; tipoRet := Expr.tipo
        }else if(Follows.SENTSIMPLE_FOLLOW().contains(sigToken.getTipoToken())){
            escribir(13);
            return new Atributos(Tipo.OK, Tipo.VACIO);              // SEM: tipo := tipoOK; tipoRet := vacio
        }else{
            errorSintactico(5);
            return new Atributos(Tipo.ERROR);
        }
    }

    // SEM: PromptArg -> id | ( PromptArg )   (reglas 61 y 62; ver nota). Devuelve PromptArg.tipo
    public String promptArg() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(61);
            int pos = posId(sigToken);
            int linea = lineaActual();
            equiparar(Lista_tokens.id);
            return sem.buscaTipoTS(pos, linea);
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(62);
            equiparar(Lista_tokens.parentesisA);
            String t = promptArg();
            equiparar(Lista_tokens.parentesisC);
            return t;
        } else {
            errorSintactico(20);                                    // SEM: codigo NUEVO, hay que anadirlo al gestor
            return Tipo.ERROR;
        }
    }

    // SEM: devuelve AtribLlamadaFuncion.tipo (producto de tipos de los argumentos, o vacio)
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

    // SEM: devuelve Tipo.tipo
    public String tipo() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.STRING)) {
            escribir(54);
            equiparar(Lista_tokens.STRING);
            return Tipo.CADENA;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.INT)) {
            escribir(55);
            equiparar(Lista_tokens.INT);
            return Tipo.ENTERO;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.BOOLEAN)) {
            escribir(56);
            equiparar(Lista_tokens.BOOLEAN);
            return Tipo.LOGICO;
        } else if (sigToken.getTipoToken().equals(Lista_tokens.FLOAT)) {
            escribir(57);
            equiparar(Lista_tokens.FLOAT);
            return Tipo.REAL;
        } else {
            errorSintactico(9);
            return Tipo.ERROR;
        }
    }

    // SEM: devuelve Declaracion.tipo
    public String declaracion() throws IOException, NullTokenException {
        escribir(38);
        sem.setZonaDecl(true);                                      // SEM: {zonaDecl = true}, ANTES de equiparar: ese equiparar lee el id
        equiparar(Lista_tokens.LET);
        int pos = posId(sigToken);                                  // SEM
        int linea = lineaActual();                                  // SEM
        equiparar(Lista_tokens.id);
        String t = tipo();                                          // SEM
        sem.setZonaDecl(false);                                     // SEM: {zonaDecl = false}, antes de leer el token que sigue a ';'
        equiparar(Lista_tokens.puntoComa);
        return sem.declaracion(pos, t, linea);                      // SEM
    }

    // ---------------------------------------------------------------- expresiones

    public String expr() throws IOException, NullTokenException {
        escribir(18);
        return exAsignLogico();                                     // SEM: Expr.tipo := ExAsignLogico.tipo
    }

    public String exAsignLogico() throws IOException, NullTokenException {
        escribir(19);
        int linea = lineaActual();                                  // SEM
        String izq = exAnd();
        String resto = exAsignLogico_();
        return sem.exAsignLogico(izq, resto, linea);                // SEM
    }

    public String exAsignLogico_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.asignLogico)) {
            escribir(20);
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.asignLogico);
            String der = exAsignLogico(); // asocia por la derecha
            return sem.exAsignLogico_(der, linea);                  // SEM
        } else if (Follows.EXASIGNLOGICO_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(21); // lambda
            return Tipo.VACIO;                                      // SEM
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public String exAnd() throws IOException, NullTokenException {
        escribir(22);
        int linea = lineaActual();                                  // SEM
        String izq = exMayor();
        String resto = exAnd_();
        return sem.exAnd(izq, resto, linea);                        // SEM
    }

    public String exAnd_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.and)) {
            escribir(23);
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.and);
            String der = exMayor();
            String resto = exAnd_();
            return sem.exAnd_(der, resto, linea);                   // SEM
        } else if (Follows.EXAND_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(24); // lambda
            return Tipo.VACIO;
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public String exMayor() throws IOException, NullTokenException {
        escribir(25);
        int linea = lineaActual();                                  // SEM
        String izq = exMenos();
        String resto = exMayor_();
        return sem.exMayor(izq, resto, linea);                      // SEM
    }

    public String exMayor_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.mayor)) {
            escribir(26);
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.mayor);
            String der = exMenos();
            String resto = exMayor_();
            return sem.exMayor_(der, resto, linea);                 // SEM
        } else if (Follows.EXMAYOR_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(27); // lambda
            return Tipo.VACIO;
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public String exMenos() throws IOException, NullTokenException {
        escribir(28);
        int linea = lineaActual();                                  // SEM
        String izq = exFinal();
        String resto = exMenos_();
        return sem.exMenos(izq, resto, linea);                      // SEM
    }

    public String exMenos_() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.resta)) {
            escribir(29);
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.resta);
            String der = exFinal();
            String resto = exMenos_();
            return sem.exMenos_(der, resto, linea);                 // SEM
        } else if (Follows.EXMENOS_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(30); // lambda
            return Tipo.VACIO;
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    public String exFinal() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(31);
            int pos = posId(sigToken);                                  // SEM
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.id);
            return exFinal_(pos, linea);                             // SEM: ExFinal'.pos = id.pos; ExFinal.tipo = ExFinal'.tipo
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(32);
            equiparar(Lista_tokens.parentesisA);
            String e = expr();
            equiparar(Lista_tokens.parentesisC);
            return e;                                               // SEM: ExFinal.tipo := Expr.tipo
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
            return sem.llamada(pos, args, linea);                    // SEM: buscaTipoRetorno(pos) o tipoError
        } else if (Follows.EXFINAL_FOLLOW().contains(sigToken.getTipoToken())) {
            escribir(37); // lambda
            return sem.buscaTipoTS(pos, linea);                     // SEM: ExFinal'.tipo = buscaTipoTS(pos)
        } else {
            errorSintactico(10);
            return Tipo.ERROR;
        }
    }

    // ---------------------------------------------------------------- do-while y condiciones

    public Atributos sentComp() throws IOException, NullTokenException {
        escribir(39);
        equiparar(Lista_tokens.DO);
        equiparar(Lista_tokens.llaveA);
        Atributos cuerpo = cuerpo();                                // SEM
        equiparar(Lista_tokens.llaveC);
        equiparar(Lista_tokens.WHILE);
        equiparar(Lista_tokens.parentesisA);
        String cond = condicion();                                  // SEM: la regla 40 pasa a su propio metodo
        equiparar(Lista_tokens.parentesisC);
        equiparar(Lista_tokens.puntoComa);
        return sem.sentComp(cuerpo, cond);                          // SEM
    }

    // SEM: Condicion -> OperandoLog RestoCondicion (regla 40). Estaba repetido en sentComp y operandoLog.
    private String condicion() throws IOException, NullTokenException {
        if (First_Follow.CONDICIONFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(40);
            int linea = lineaActual();
            String op = operandoLog();
            String resto = restoCondicion();
            return sem.condicion(op, resto, linea);
        } else {
            errorSintactico(15);
            return Tipo.ERROR;
        }
    }

    public String restoCondicion() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.and)) {
            escribir(41);
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.and);
            String op = operandoLog();
            String resto = restoCondicion();
            return sem.restoCondicion(op, resto, linea);            // SEM
        } else if (Follows.RESTOCONDICIONFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(42); // lambda
            return Tipo.OK;                                         // SEM: RestoCondicion.tipo := tipoOK
        } else {
            errorSintactico(16);
            return Tipo.ERROR;
        }
    }

    public String operandoLog() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.id)) {
            escribir(43);
            int pos = posId(sigToken);                                  // SEM
            int linea = lineaActual();                              // SEM
            equiparar(Lista_tokens.id);
            return sem.buscaTipoTS(pos, linea);                     // SEM: OperandoLog.tipo = buscaTipoTS(id.pos)
        } else if (sigToken.getTipoToken().equals(Lista_tokens.parentesisA)) {
            escribir(44);
            equiparar(Lista_tokens.parentesisA);
            String c = condicion();                                 // SEM
            equiparar(Lista_tokens.parentesisC);
            return c;                                               // SEM: OperandoLog.tipo = Condicion.tipo
        } else {
            errorSintactico(17);
            return Tipo.ERROR;
        }
    }

    // SEM: TipoRetorno.tipo (void es Tipo.VOID, no vacio)
    public String tipoRetorno() throws IOException, NullTokenException {
        if (sigToken.getTipoToken().equals(Lista_tokens.VOID)) {
            escribir(59);
            equiparar(Lista_tokens.VOID);
            return Tipo.VOID;
        } else if (First_Follow.TIPOFIRSTFOLLOW().contains(sigToken.getTipoToken())) {
            escribir(58);
            return tipo();
        } else {
            errorSintactico(18);
            return Tipo.ERROR;
        }
    }
}
