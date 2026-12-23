package es.upm.fi.pdl.grupo17.analizador_semantico;

import java.util.HashMap;

import es.upm.fi.pdl.grupo17.analizador_semantico.excepcion_semantica.ErrorSemanticoException;
import es.upm.fi.pdl.grupo17.gestor_errores.GestorErroresSemantico;
import es.upm.fi.pdl.grupo17.tabla_simbolos.TSMain;
import es.upm.fi.pdl.grupo17.tabla_simbolos.tslib.TS_Gestor;


 // En vez de lanzar excepciones al primer fallo, propagamos Tipo.ERROR hacia arriba
 // para poder detectar varios errores semanticos independientes en una misma pasada.

public class A_sem {

    private static final String ATR_DESPL="Despl";
    private static final String ATR_NUM="NumParam";
    private static final String ATR_PARAM ="TipoParam";
    private static final String ATR_RET="TipoDev";
    private static final String ATR_ETIQ="Etiq";

    private TS_Gestor ts;
    private boolean zonaDecl = false; // true cuando el sintactico esta leyendo un let o cabecera de funcion
    private boolean hayTSL = false;
    private String tipoRetornoActual = null;
    private int desplG = 0;
    private int desplL = 0;

    // La TS de la practica no tiene metodo para recuperar el lexema a partir de la posicion, asi que
    // hemos decidido guardarlos aqui para poder poner el nombre de la variable en los mensajes de error.
    private HashMap<Integer, String> nombresG = new HashMap<>();
    private HashMap<Integer, String> nombresL = new HashMap<>();

    public A_sem() {
        ts = TSMain.gestor;
    }

    // --- Auxiliares y gestion de TS ---

    private void error(int linea, String msg) throws ErrorSemanticoException {
        GestorErroresSemantico.error(linea, msg);
        throw new ErrorSemanticoException();
    }

    public boolean hayErrores() {
        return GestorErroresSemantico.hayErrores();
    }

    // En la libreria de la TS las posiciones > 0 son de la global y < 0 de la local
    private String getNombre(int pos) {
        String n;
        if (pos > 0) {
            n = nombresG.get(pos);
        } else {
            n = nombresL.get(pos);
        }
        if (n == null) {
            return "#" + pos;
        }
        return n;
    }

    private String mostrarArgs(String producto) {
        if (producto.equals(Tipo.VACIO)) {
            return "sin argumentos";
        }
        return producto;
    }

    // Adapta tipos internos a lo que escribe tslib en TipoParam/TipoRetorno (sin normalizar())
    private String aTipoTS(String t) {
        if (t == null) return null;
        if (t.equals(Tipo.LOGICO)) return "logico";
        if (t.equals(Tipo.VOID)) return Tipo.VACIO;
        return t;
    }

    private String desdeTipoTS(String t) {
        if (t == null) return null;
        if (t.equals("logico")) return Tipo.LOGICO;
        if (t.equals(Tipo.VACIO)) return Tipo.VOID;
        return t;
    }

    // Comprobamos pos < 0 porque una variable no declarada usada dentro de una funcion es global
    private void insertarVariable(int pos, String tipo) {
        ts.setTipo(pos, tipo);
        if (pos < 0) {
            ts.setValorAtributoEnt(pos, ATR_DESPL, desplL);
            desplL += Tipo.ancho(tipo);
        } else {
            ts.setValorAtributoEnt(pos, ATR_DESPL, desplG);
            desplG += Tipo.ancho(tipo);
        }
    }

    public void setZonaDecl(boolean valor) {
        zonaDecl = valor;
    }

    public void setTipoRetornoActual(String retorno) {
        tipoRetornoActual = retorno;
    }

    // Lo llama el lexico al leer un id. Si estamos declarando lo mete en la tabla actual.
    // Si no, lo busca y si no existe lo mete en la global sin el tipo.
    public int posId(String lexema) {
        int pos;
        if (zonaDecl) {
            if (hayTSL) {
                pos = ts.getEntradaTSLocal(lexema);
                if (pos == 0) pos = ts.addEntradaTSLocal(lexema);
            } else {
                pos = ts.getEntradaTSGlobal(lexema);
                if (pos == 0) pos = ts.addEntradaTSGlobal(lexema);
            }
        } else {
            pos = ts.getEntradaTS(lexema);
            if (pos == 0) {
                pos = ts.addEntradaTSGlobal(lexema);
            }
        }

        if (pos > 0) {
            nombresG.put(pos, lexema);
        } else if (pos < 0) {
            nombresL.put(pos, lexema);
        }
        return pos;
    }

    // Si el identificador no esta declarado previamente, se declara implicitamente como global entero
    public String buscaTipoTS(int pos, int linea) {
        if (pos == 0) {
            error(linea, "El identificador no se encuentra en la tabla de simbolos");
            return Tipo.ERROR;
        }
        String t = ts.getTipo(pos);
        if (t == null) {
            insertarVariable(pos, Tipo.ENTERO);
            return Tipo.ENTERO;
        }
        return t;
    }

    // --- Declaraciones y funciones ---

    public String declaracion(int pos, String tipo, int linea) {
        if (ts.getTipo(pos) != null) {
            error(linea, getNombre(pos) + " ya esta declarado");
            return Tipo.ERROR;
        }
        insertarVariable(pos, tipo);
        return Tipo.OK;
    }

    public void crearTSL() {
        TSMain.abrirLocal();
        hayTSL = true;
        tipoRetornoActual = null;
        desplL = 0;
        nombresL.clear();
    }

    // Se llama antes de analizar el resto de parametros para que los desplazamientos
    // sigan el orden de declaracion
    public String parametro(int pos, String tipo, int linea) {
        if (ts.getTipo(pos) != null) {
            error(linea, "El parametro '" + getNombre(pos) + "' esta duplicado");
            return Tipo.ERROR;
        }
        insertarVariable(pos, tipo);
        return tipo;
    }

    // Se rellena antes de analizar el cuerpo por si la funcion es recursiva
    public void anadirTipoFuncion(int pos, String params, String retorno, int linea) {
        if (ts.getTipo(pos) != null) {
            error(linea, "El identificador '" + getNombre(pos) + "' ya esta declarado");
            return;
        }
        ts.setTipo(pos, Tipo.FUNCION);
        String[] ps = Tipo.separar(params).toArray(new String[0]);
        for (int i = 0; i < ps.length; i++) {
            ps[i] = aTipoTS(ps[i]);
        }
        ts.setValorAtributoEnt(pos, ATR_NUM, ps.length);
        ts.setValorAtributoLista(pos, ATR_PARAM, ps);
        ts.setValorAtributoCad(pos, ATR_RET, aTipoTS(retorno));
        ts.setValorAtributoCad(pos, ATR_ETIQ, "Et_" + getNombre(pos));
    }

    public String finalizarFuncion(int pos, String params, Atributos cuerpo, String retorno, int linea) {
        // En PdL-JS no es obligatorio que una funcion tenga sentencia return;
        // si aparece alguna, su validez ya se ha comprobado en sentReturn.
        TSMain.cerrarLocal();
        hayTSL = false;
        tipoRetornoActual = null;
        nombresL.clear();

        if (cuerpo.tipo.equals(Tipo.OK) && !params.equals(Tipo.ERROR)) {
            return Tipo.OK;
        }
        return Tipo.ERROR;
    }

    // --- Llamadas y sentencias ---

    public String atribLlamada(String tipoExpr, String tipoResto) {
        if (tipoExpr.equals(Tipo.ERROR) || tipoResto.equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }
        return Tipo.producto(tipoExpr, tipoResto);
    }

    public String llamada(int pos, String tipoArgs, int linea) {
        String t = ts.getTipo(pos);
        if (t == null) {
            error(linea, "La funcion '" + getNombre(pos) + "' no esta declarada");
            return Tipo.ERROR;
        }
        if (!t.equals(Tipo.FUNCION)) {
            error(linea, "'" + getNombre(pos) + "' no es una funcion");
            return Tipo.ERROR;
        }
        if (tipoArgs.equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }

        String[] paramsTS = ts.getValorAtributoLista(pos, ATR_PARAM);
        String[] paramsInt = new String[paramsTS == null ? 0 : paramsTS.length];
        for (int i = 0; i < paramsInt.length; i++) {
            paramsInt[i] = desdeTipoTS(paramsTS[i]);
        }
        String esperado = Tipo.juntar(paramsInt);
        if (!esperado.equals(tipoArgs)) {
            error(linea, "Llamada a '" + getNombre(pos) + "': se esperaba (" + mostrarArgs(esperado)
                    + ") y se recibe (" + mostrarArgs(tipoArgs) + ")");
            return Tipo.ERROR;
        }

        String ret = ts.getValorAtributoCad(pos, ATR_RET);
        if (ret == null) {
            return Tipo.ERROR;
        }
        return desdeTipoTS(ret);
    }

    public String llamadaSentencia(int pos, String tipoArgs, int linea) {
        if (llamada(pos, tipoArgs, linea).equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }
        return Tipo.OK;
    }

    public String asignacion(int pos, String tipoExpr, int linea) {
        String tipoId = ts.getTipo(pos);

        if (tipoExpr.equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }
        // Si no esta declarada, hereda el tipo de la expresion
        if (tipoId == null) {
            if (Tipo.esEntradaSalida(tipoExpr) || tipoExpr.equals(Tipo.LOGICO)) {
                insertarVariable(pos, tipoExpr);
                return Tipo.OK;
            }
            error(linea, "Tipo no valido para la variable '" + getNombre(pos) + "'");
            return Tipo.ERROR;
        }

        if (tipoId.equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }
        if (tipoId.equals(Tipo.FUNCION)) {
            error(linea, "No se puede asignar a la funcion '" + getNombre(pos) + "'");
            return Tipo.ERROR;
        }
        if (tipoId.equals(tipoExpr)) {
            return Tipo.OK;
        }
        error(linea, "Asignacion incompatible: '" + getNombre(pos) + "' es " + tipoId + " y la expresion es " + tipoExpr);
        return Tipo.ERROR;
    }

    public String asignacionLogica(int pos, String tipoExpr, int linea) {
        String tipoId = buscaTipoTS(pos, linea);
        if (tipoId.equals(Tipo.ERROR) || tipoExpr.equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }
        if (tipoId.equals(Tipo.FUNCION)) {
            error(linea, "No se puede asignar a la funcion '" + getNombre(pos) + "'");
            return Tipo.ERROR;
        }
        if (tipoId.equals(Tipo.LOGICO) && tipoExpr.equals(Tipo.LOGICO)) {
            return Tipo.OK;
        }
        error(linea, "Asignacion logica incompatible: '" + getNombre(pos) + "' es " + tipoId + " y la expresion es " + tipoExpr);
        return Tipo.ERROR;
    }

    public String echo(String tipoExpr, int linea) {
        if (tipoExpr.equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }
        if (Tipo.esEntradaSalida(tipoExpr)) {
            return Tipo.OK;
        }
        error(linea, "echo solo admite " + Tipo.ENTERO + ", " + Tipo.REAL + " o " + Tipo.CADENA
                + " (recibe " + tipoExpr + ")");
        return Tipo.ERROR;
    }

    public String prompt(String tipoArg, int linea) {
        if (tipoArg.equals(Tipo.ERROR)) {
            return Tipo.ERROR;
        }
        if (Tipo.esEntradaSalida(tipoArg)) {
            return Tipo.OK;
        }
        error(linea, "prompt solo admite variables " + Tipo.ENTERO + ", " + Tipo.REAL + " o " + Tipo.CADENA
                + " (la variable es " + tipoArg + ")");
        return Tipo.ERROR;
    }

    public Atributos sentReturn(Atributos r, int linea) {
        if (!hayTSL) {
            error(linea, "La sentencia return solo puede utilizarse dentro de una funcion");
            return new Atributos(Tipo.ERROR, r.tipoRet);
        }
        if (r.tipo.equals(Tipo.ERROR)) {
            return new Atributos(Tipo.ERROR, r.tipoRet);
        }
        if (tipoRetornoActual == null) {
            return new Atributos(Tipo.ERROR, r.tipoRet);
        }
        if (tipoRetornoActual.equals(Tipo.VOID)) {
            if (r.tipoRet.equals(Tipo.VACIO)) {
                return new Atributos(Tipo.OK, Tipo.VACIO);
            }
            error(linea, "Una funcion void no puede devolver un valor en return");
            return new Atributos(Tipo.ERROR, r.tipoRet);
        }
        if (r.tipoRet.equals(Tipo.VACIO)) {
            error(linea, "La sentencia return debe devolver un valor de tipo " + tipoRetornoActual);
            return new Atributos(Tipo.ERROR, Tipo.VACIO);
        }
        if (r.tipoRet.equals(tipoRetornoActual)) {
            return new Atributos(Tipo.OK, r.tipoRet);
        }
        error(linea, "El tipo devuelto por return (" + r.tipoRet
                + ") no coincide con el tipo de retorno de la funcion (" + tipoRetornoActual + ")");
        return new Atributos(Tipo.ERROR, r.tipoRet);
    }

    public Atributos sentIf(String tipoExpr, Atributos s1, int linea) {
        if (!tipoExpr.equals(Tipo.ERROR) && !tipoExpr.equals(Tipo.LOGICO)) {
            error(linea, "La condicion del if debe ser " + Tipo.LOGICO + " (es " + tipoExpr + ")");
        }
        if (tipoExpr.equals(Tipo.LOGICO) && s1.tipo.equals(Tipo.OK)) {
            return new Atributos(Tipo.OK, s1.tipoRet);
        }
        return new Atributos(Tipo.ERROR, s1.tipoRet);
    }

    public Atributos sentComp(Atributos cuerpo, String tipoCond, int linea) {
        if (!tipoCond.equals(Tipo.ERROR) && !tipoCond.equals(Tipo.LOGICO)) {
            error(linea, "La condicion del while debe ser " + Tipo.LOGICO + " (es " + tipoCond + ")");
        }
        if (cuerpo.tipo.equals(Tipo.OK) && tipoCond.equals(Tipo.LOGICO)) {
            return new Atributos(Tipo.OK, cuerpo.tipoRet);
        }
        return new Atributos(Tipo.ERROR, cuerpo.tipoRet);
    }

    public Atributos cuerpo(Atributos sent, Atributos resto, int linea) {
        String tipoRet = sent.tipoRet.equals(Tipo.VACIO) ? resto.tipoRet : sent.tipoRet;
        if (!sent.tipo.equals(Tipo.OK) || !resto.tipo.equals(Tipo.OK)) {
            return new Atributos(Tipo.ERROR, tipoRet);
        }
        return new Atributos(Tipo.OK, tipoRet);
    }

    public Atributos cuerpoDecl(String tipoDecl, Atributos resto) {
        String t = Tipo.ambosOk(tipoDecl, resto.tipo);
        return new Atributos(t, resto.tipoRet);
    }

    // --- Expresiones ---
    // Los metodos acabados en _ resuelven la parte derecha despues del operador
    // Si van por lambda devuelven VACIO y el metodo padre devuelve el tipo del operador izquierdo

    public String exAnd(String exMayor, String resto, int linea) {
        if (resto.equals(Tipo.VACIO)) return exMayor;
        if (exMayor.equals(Tipo.ERROR) || resto.equals(Tipo.ERROR)) return Tipo.ERROR;
        if (exMayor.equals(Tipo.LOGICO) && resto.equals(Tipo.LOGICO)) return Tipo.LOGICO;
        error(linea, "El operador && requiere operandos " + Tipo.LOGICO + " (recibe " + exMayor + " y " + resto + ")");
        return Tipo.ERROR;
    }
public String exAsignLogico(String exAnd, String resto, int linea) {
    if (resto.equals(Tipo.VACIO)) return exAnd;
    if (exAnd.equals(Tipo.ERROR) || resto.equals(Tipo.ERROR)) return Tipo.ERROR;

    if (exAnd.equals(Tipo.LOGICO) && resto.equals(Tipo.LOGICO)) {
        return Tipo.LOGICO;
    }

    error(linea, "El operador |= requiere operandos logicos");
    return Tipo.ERROR;
}

public String exAsignLogico_(String exAsignLogico, int linea) {
    if (exAsignLogico.equals(Tipo.ERROR)) return Tipo.ERROR;
    if (exAsignLogico.equals(Tipo.LOGICO)) return Tipo.LOGICO;

    error(linea, "El operador |= requiere operandos logicos");
    return Tipo.ERROR;
}

    public String exAnd_(String exMayor, String resto, int linea) {
        if (exMayor.equals(Tipo.ERROR) || resto.equals(Tipo.ERROR)) return Tipo.ERROR;
        if (exMayor.equals(Tipo.LOGICO) && (resto.equals(Tipo.LOGICO) || resto.equals(Tipo.VACIO))) {
            return Tipo.LOGICO;
        }
        String mal = exMayor.equals(Tipo.LOGICO) ? resto : exMayor;
        error(linea, "El operador && requiere operandos " + Tipo.LOGICO + " (hay un " + mal + ")");
        return Tipo.ERROR;
    }

    public String exMayor(String exMenos, String resto, int linea) {
        if (resto.equals(Tipo.VACIO)) return exMenos;
        if (exMenos.equals(Tipo.ERROR) || resto.equals(Tipo.ERROR)) return Tipo.ERROR;
        if (Tipo.esNumerico(exMenos) && exMenos.equals(resto)) return Tipo.LOGICO;
        error(linea, "El operador > requiere dos operandos del mismo tipo " + Tipo.ENTERO + " o " + Tipo.REAL
                + " (recibe " + exMenos + " y " + resto + ")");
        return Tipo.ERROR;
    }
    // El operador > no es asociativo en nuestra gramatica
    public String exMayor_(String exMenos, String resto, int linea) {
        if (exMenos.equals(Tipo.ERROR) || resto.equals(Tipo.ERROR)) return Tipo.ERROR;
        if (!resto.equals(Tipo.VACIO)) {
            error(linea, "El operador > no se puede encadenar");
            return Tipo.ERROR;
        }
        if (Tipo.esNumerico(exMenos)) return exMenos;
        error(linea, "El operador > requiere operandos " + Tipo.ENTERO + " o " + Tipo.REAL + " (hay un " + exMenos + ")");
        return Tipo.ERROR;
    }

    public String exMenos(String exFinal, String resto, int linea) {
        if (resto.equals(Tipo.VACIO)) return exFinal;
        if (exFinal.equals(Tipo.ERROR) || resto.equals(Tipo.ERROR)) return Tipo.ERROR;
        if (Tipo.esNumerico(exFinal) && exFinal.equals(resto)) return exFinal;
        error(linea, "El operador - requiere dos operandos del mismo tipo " + Tipo.ENTERO + " o " + Tipo.REAL
                + " (recibe " + exFinal + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exMenos_(String exFinal, String resto, int linea) {
        if (exFinal.equals(Tipo.ERROR) || resto.equals(Tipo.ERROR)) return Tipo.ERROR;
        if (!Tipo.esNumerico(exFinal)) {
            error(linea, "El operador - requiere operandos " + Tipo.ENTERO + " o " + Tipo.REAL + " (hay un " + exFinal + ")");
            return Tipo.ERROR;
        }
        if (resto.equals(Tipo.VACIO) || resto.equals(exFinal)) return exFinal;
        error(linea, "El operador - requiere operandos del mismo tipo (hay " + exFinal + " y " + resto + ")");
        return Tipo.ERROR;
    }
}
