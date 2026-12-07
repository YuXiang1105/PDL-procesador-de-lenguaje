package es.upm.fi.pdl.grupo17.analizador_semantico;

import java.util.HashMap;
import java.util.Map;

import es.upm.fi.pdl.grupo17.gestor_errores.GestorErroresSemantico;
import es.upm.fi.pdl.grupo17.tabla_simbolos.tslib.TS_Gestor;

public class A_sem {

    // nombres de los atributos de la TS (se definen en el constructor)
    private static final String ATR_DESPL  = "despl";
    private static final String ATR_NUM    = "numParam";
    private static final String ATR_PARAM  = "tipoParam";
    private static final String ATR_RET    = "tipoRetorno";

    private final TS_Gestor ts;
    private boolean zonaDecl = false;   // S' : zonadecl := false
    private boolean hayTSL = false;     // TSL != null
    private int desplG = 0;             // S' : desplG := 0
    private int desplL = 0;

    // solo para los mensajes de error: la TS no devuelve el lexema a partir de la posicion
    private final Map<Integer, String> nombresG = new HashMap<>();
    private final Map<Integer, String> nombresL = new HashMap<>();

    public A_sem(String ficheroTS) {
        ts = new TS_Gestor(ficheroTS);
        ts.createTPalabrasReservadas();
        ts.createAtributo(ATR_DESPL, TS_Gestor.DescripcionAtributo.DIR, TS_Gestor.TipoDatoAtributo.ENTERO);
        ts.createAtributo(ATR_NUM, TS_Gestor.DescripcionAtributo.NUM_PARAM, TS_Gestor.TipoDatoAtributo.ENTERO);
        ts.createAtributo(ATR_PARAM, TS_Gestor.DescripcionAtributo.TIPO_PARAM, TS_Gestor.TipoDatoAtributo.LISTA);
        ts.createAtributo(ATR_RET, TS_Gestor.DescripcionAtributo.TIPO_RET, TS_Gestor.TipoDatoAtributo.CADENA);
        ts.createTSGlobal();
    }

    private static void error(int linea, String msg) {
        GestorErroresSemantico.error(linea, msg);
    }

    public boolean hayErrores() {
        return GestorErroresSemantico.hayErrores();
    }

    private String nombre(int pos) {
        String n = (pos > 0) ? nombresG.get(pos) : nombresL.get(pos);
        return (n != null) ? n : "#" + pos;
    }

    private static String mostrar(String producto) {
        return Tipo.VACIO.equals(producto) ? "sin argumentos" : producto;
    }

    // La TS devuelve un codigo != 0 si algo falla (p. ej. un tipo que no acepta): se avisa por stderr. 
    private static void comprobar(int codigo, String operacion) {
        if (codigo != 0) System.err.println("[A_sem] la TS ha rechazado " + operacion + " (codigo " + codigo + ")");
    }

    private void ponerTipo(int pos, String tipo) {
        comprobar(ts.setTipo(pos, tipo), "setTipo(" + pos + ", " + tipo + ")");
    }

    // insertaTipoTS + insertaDespTS + despl := despl + Tipo.ancho, en la tabla que corresponda. 
    private void insertarVariable(int pos, String tipo) {
        ponerTipo(pos, tipo);
        if (hayTSL) {
            comprobar(ts.setValorAtributoEnt(pos, ATR_DESPL, desplL), "despl de " + pos);
            desplL += Tipo.ancho(tipo);
        } else {
            comprobar(ts.setValorAtributoEnt(pos, ATR_DESPL, desplG), "despl de " + pos);
            desplG += Tipo.ancho(tipo);
        }
    }

    // {zonadecl := true/false}: lo consulta posId, asi que el parser lo cambia antes de equiparar el token que lo lee. 
    public void setZonaDecl(boolean valor) {
        zonaDecl = valor;
    }

    public int posId(String lexema) {
        int pos;
        if (zonaDecl) {
            pos = hayTSL ? ts.getEntradaTSLocal(lexema) : ts.getEntradaTSGlobal(lexema);
            if (pos == 0) pos = hayTSL ? ts.addEntradaTSLocal(lexema) : ts.addEntradaTSGlobal(lexema);
        } else {
            pos = ts.getEntradaTS(lexema);
            if (pos == 0) pos = ts.addEntradaTSGlobal(lexema);
        }
        if (pos > 0) nombresG.put(pos, lexema); else if (pos < 0) nombresL.put(pos, lexema);
        return pos;
    }

    // Vuelca la tabla global al fichero de la TS y la destruye. 
    public void destruirTSG() {
        ts.write(TS_Gestor.Tabla.GLOBAL);
        ts.destroy(TS_Gestor.Tabla.GLOBAL);
        ts.destroy(TS_Gestor.Tabla.PALRES);
    }
    
    public String buscaTipoTS(int pos, int linea) {
        String t = ts.getTipo(pos);
        if (t == null) {
            error(linea, "El identificador '" + nombre(pos) + "' no esta declarado");
            return Tipo.ERROR;
        }
        return t;
    }

    public String declaracion(int pos, String tipo, int linea) {
        if (ts.getTipo(pos) != null) {
            error(linea, "El identificador '" + nombre(pos) + "' ya esta declarado en este ambito");
            return Tipo.ERROR;
        }
        insertarVariable(pos, tipo);
        return Tipo.OK;
    }

    public void crearTSL() {
        comprobar(ts.createTSLocal(), "createTSLocal");
        hayTSL = true;
        desplL = 0;
        nombresL.clear();
    }
    
    public Atributos parametro(int pos, String tipo, Atributos resto, int linea) {
        String t = Tipo.OK;
        if (ts.getTipo(pos) != null) {
            error(linea, "El parametro '" + nombre(pos) + "' esta duplicado");
            t = Tipo.ERROR;
        } else {
            insertarVariable(pos, tipo);
        }
        if (Tipo.ERROR.equals(resto.tipo)) t = Tipo.ERROR;
        return Atributos.params(t, Tipo.producto(tipo, resto.tipoValor));
    }

    public void anadirTipoFuncion(int pos, String params, String retorno, int linea) {
        if (ts.getTipo(pos) != null) {
            error(linea, "El identificador '" + nombre(pos) + "' ya esta declarado");
            return;
        }
        ponerTipo(pos, Tipo.FUNCION);
        String[] ps = Tipo.separar(params).toArray(new String[0]);
        comprobar(ts.setValorAtributoEnt(pos, ATR_NUM, ps.length), "numParam de " + pos);
        comprobar(ts.setValorAtributoLista(pos, ATR_PARAM, ps), "tipoParam de " + pos);
        comprobar(ts.setValorAtributoCad(pos, ATR_RET, retorno), "tipoRetorno de " + pos);
    }

    
    public String finalizarFuncion(int pos, Atributos params, Atributos cuerpo, String retorno, int linea) {
        String esperado = Tipo.VOID.equals(retorno) ? Tipo.VACIO : retorno;
        boolean retOk = cuerpo.tipoRet.equals(esperado);
        if (Tipo.OK.equals(cuerpo.tipo) && !retOk) {     // si el cuerpo ya tenia errores, estan informados
            String f = nombre(pos);
            if (Tipo.VACIO.equals(cuerpo.tipoRet)) {
                error(linea, "La funcion '" + f + "' debe devolver " + retorno + " pero no tiene ningun return con valor");
            } else if (Tipo.VOID.equals(retorno)) {
                error(linea, "La funcion '" + f + "' es void pero un return devuelve " + cuerpo.tipoRet);
            } else {
                error(linea, "La funcion '" + f + "' devuelve " + cuerpo.tipoRet + " pero se declaro " + retorno);
            }
        }
        ts.write(TS_Gestor.Tabla.LOCAL);
        ts.destroy(TS_Gestor.Tabla.LOCAL);
        hayTSL = false;
        nombresL.clear();
        return (Tipo.OK.equals(cuerpo.tipo) && retOk && Tipo.OK.equals(params.tipo)) ? Tipo.OK : Tipo.ERROR;
    }

    public String atribLlamada(String tipoExpr, String tipoResto) {
        if (Tipo.ERROR.equals(tipoExpr) || Tipo.ERROR.equals(tipoResto)) return Tipo.ERROR;
        return Tipo.producto(tipoExpr, tipoResto);
    }

    public String llamada(int pos, String tipoArgs, int linea) {
        String t = ts.getTipo(pos);
        if (t == null) {
            error(linea, "La funcion '" + nombre(pos) + "' no esta declarada");
            return Tipo.ERROR;
        }
        if (!Tipo.FUNCION.equals(t)) {
            error(linea, "'" + nombre(pos) + "' no es una funcion");
            return Tipo.ERROR;
        }
        if (Tipo.ERROR.equals(tipoArgs)) return Tipo.ERROR;
        String esperado = Tipo.juntar(ts.getValorAtributoLista(pos, ATR_PARAM));   // buscaTipoParam(pos)
        if (!esperado.equals(tipoArgs)) {
            error(linea, "Llamada a '" + nombre(pos) + "': se esperaba (" + mostrar(esperado)
                    + ") y se recibe (" + mostrar(tipoArgs) + ")");
            return Tipo.ERROR;
        }
        String ret = ts.getValorAtributoCad(pos, ATR_RET);                          // buscaTipoRetorno(pos)
        return (ret != null) ? ret : Tipo.ERROR;
    }

    public String llamadaSentencia(int pos, String tipoArgs, int linea) {
        return Tipo.ERROR.equals(llamada(pos, tipoArgs, linea)) ? Tipo.ERROR : Tipo.OK;
    }

    public String asignacion(int pos, String tipoExpr, int linea) {
        String tipoId = buscaTipoTS(pos, linea);
        if (Tipo.ERROR.equals(tipoId) || Tipo.ERROR.equals(tipoExpr)) return Tipo.ERROR;
        if (Tipo.FUNCION.equals(tipoId)) {
            error(linea, "No se puede asignar a la funcion '" + nombre(pos) + "'");
            return Tipo.ERROR;
        }
        if (tipoId.equals(tipoExpr)) return Tipo.OK;
        error(linea, "Asignacion incompatible: '" + nombre(pos) + "' es " + tipoId + " y la expresion es " + tipoExpr);
        return Tipo.ERROR;
    }

    public String echo(String tipoExpr, int linea) {
        if (Tipo.ERROR.equals(tipoExpr)) return Tipo.ERROR;
        if (Tipo.esEntradaSalida(tipoExpr)) return Tipo.OK;
        error(linea, "echo solo admite " + Tipo.ENTERO + ", " + Tipo.REAL + " o " + Tipo.CADENA
                + " (recibe " + tipoExpr + ")");
        return Tipo.ERROR;
    }

    public String prompt(String tipoArg, int linea) {
        if (Tipo.ERROR.equals(tipoArg)) return Tipo.ERROR;
        if (Tipo.esEntradaSalida(tipoArg)) return Tipo.OK;
        error(linea, "prompt solo admite variables " + Tipo.ENTERO + ", " + Tipo.REAL + " o " + Tipo.CADENA
                + " (la variable es " + tipoArg + ")");
        return Tipo.ERROR;
    }

    public Atributos sentReturn(Atributos r) {
        return new Atributos(Tipo.ERROR.equals(r.tipo) ? Tipo.ERROR : Tipo.OK, r.tipoRet);
    }

    public Atributos sentIf(String tipoExpr, Atributos s1, int linea) {
        if (!Tipo.ERROR.equals(tipoExpr) && !Tipo.LOGICO.equals(tipoExpr)) {
            error(linea, "La condicion del if debe ser " + Tipo.LOGICO + " (es " + tipoExpr + ")");
        }
        boolean ok = Tipo.LOGICO.equals(tipoExpr) && Tipo.OK.equals(s1.tipo);
        return new Atributos(ok ? Tipo.OK : Tipo.ERROR, s1.tipoRet);
    }

    public Atributos sentComp(Atributos cuerpo, String tipoCond) {
        boolean ok = Tipo.OK.equals(cuerpo.tipo) && Tipo.LOGICO.equals(tipoCond);
        return new Atributos(ok ? Tipo.OK : Tipo.ERROR, cuerpo.tipoRet);
    }

    public Atributos cuerpo(Atributos sent, Atributos resto, int linea) {
        String tipoRet = Tipo.VACIO.equals(sent.tipoRet) ? resto.tipoRet : sent.tipoRet;
        if (!Tipo.OK.equals(sent.tipo) || !Tipo.OK.equals(resto.tipo)) return new Atributos(Tipo.ERROR, tipoRet);
        if (!Tipo.VACIO.equals(sent.tipoRet) && !Tipo.VACIO.equals(resto.tipoRet)
                && !sent.tipoRet.equals(resto.tipoRet)) {
            error(linea, "Los return de una misma funcion devuelven tipos distintos ("
                    + sent.tipoRet + " y " + resto.tipoRet + ")");
            return new Atributos(Tipo.ERROR, tipoRet);
        }
        return new Atributos(Tipo.OK, tipoRet);
    }

    public Atributos cuerpoDecl(String tipoDecl, Atributos resto) {
        String t = Tipo.ambosOk(tipoDecl, resto.tipo);
        return new Atributos(t, resto.tipoRet);
    }

    public String condicion(String operando, String resto, int linea) {
        if (Tipo.LOGICO.equals(operando) && Tipo.OK.equals(resto)) return Tipo.LOGICO;
        avisarOperando(operando, linea);
        return Tipo.ERROR;
    }

    public String restoCondicion(String operando, String resto, int linea) {
        if (Tipo.LOGICO.equals(operando) && Tipo.OK.equals(resto)) return Tipo.OK;
        avisarOperando(operando, linea);
        return Tipo.ERROR;
    }

    private static void avisarOperando(String operando, int linea) {
        if (!Tipo.ERROR.equals(operando) && !Tipo.LOGICO.equals(operando)) {
            error(linea, "Los operandos de la condicion deben ser " + Tipo.LOGICO + " (hay un " + operando + ")");
        }
    }

    public String exAsignLogico(String exAnd, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exAnd;
        if (Tipo.ERROR.equals(exAnd) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exAnd) && Tipo.LOGICO.equals(resto)) return Tipo.LOGICO;
        error(linea, "El operador |= requiere operandos " + Tipo.LOGICO + " (recibe " + exAnd + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exAsignLogico_(String exAsignLogico, int linea) {
        if (Tipo.ERROR.equals(exAsignLogico)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exAsignLogico)) return Tipo.LOGICO;
        error(linea, "El operador |= requiere operandos " + Tipo.LOGICO + " (el derecho es " + exAsignLogico + ")");
        return Tipo.ERROR;
    }

    public String exAnd(String exMayor, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exMayor;
        if (Tipo.ERROR.equals(exMayor) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exMayor) && Tipo.LOGICO.equals(resto)) return Tipo.LOGICO;
        error(linea, "El operador && requiere operandos " + Tipo.LOGICO + " (recibe " + exMayor + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exAnd_(String exMayor, String resto, int linea) {
        if (Tipo.ERROR.equals(exMayor) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exMayor) && (Tipo.LOGICO.equals(resto) || Tipo.VACIO.equals(resto))) return Tipo.LOGICO;
        error(linea, "El operador && requiere operandos " + Tipo.LOGICO + " (hay un "
                + (Tipo.LOGICO.equals(exMayor) ? resto : exMayor) + ")");
        return Tipo.ERROR;
    }

    public String exMayor(String exMenos, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exMenos;
        if (Tipo.ERROR.equals(exMenos) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (exMenos.equals(resto)) return Tipo.LOGICO;
        error(linea, "El operador > requiere dos operandos del mismo tipo " + Tipo.ENTERO + " o " + Tipo.REAL
                + " (recibe " + exMenos + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exMayor_(String exMenos, String resto, int linea) {
        if (Tipo.ERROR.equals(exMenos) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (!Tipo.VACIO.equals(resto)) {
            error(linea, "El operador > no se puede encadenar");
            return Tipo.ERROR;
        }
        if (Tipo.esNumerico(exMenos)) return exMenos;
        error(linea, "El operador > requiere operandos " + Tipo.ENTERO + " o " + Tipo.REAL + " (hay un " + exMenos + ")");
        return Tipo.ERROR;
    }

    public String exMenos(String exFinal, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exFinal;
        if (Tipo.ERROR.equals(exFinal) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (exFinal.equals(resto)) return exFinal;
        error(linea, "El operador - requiere dos operandos del mismo tipo " + Tipo.ENTERO + " o " + Tipo.REAL
                + " (recibe " + exFinal + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exMenos_(String exFinal, String resto, int linea) {
        if (Tipo.ERROR.equals(exFinal) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (!Tipo.esNumerico(exFinal)) {
            error(linea, "El operador - requiere operandos " + Tipo.ENTERO + " o " + Tipo.REAL + " (hay un " + exFinal + ")");
            return Tipo.ERROR;
        }
        if (Tipo.VACIO.equals(resto) || resto.equals(exFinal)) return exFinal;
        error(linea, "El operador - requiere operandos del mismo tipo (hay " + exFinal + " y " + resto + ")");
        return Tipo.ERROR;
    }
}
