package es.upm.fi.pdl.grupo17.analizador_semantico;

import es.upm.fi.pdl.grupo17.gestor_errores.GestorErroresSemantico;

public class A_sem {

    private final TablaSimbolos tsg = new TablaSimbolos(1);  
    private TablaSimbolos tsl = null;                         
    private int numTablas = 1;
    private final StringBuilder tablasLocales = new StringBuilder();

    private static void error(int linea, String msg) {
        GestorErroresSemantico.error(linea, msg);
    }

    private Simbolo buscar(String id) {
        if (tsl != null && tsl.existe(id)) return tsl.buscar(id);
        return tsg.buscar(id);
    }

    public boolean hayErrores() {
        return GestorErroresSemantico.hayErrores();
    }

    public String volcarTS() {
        return tsg.volcar() + tablasLocales;
    }

    private static String mostrar(String producto) {
        return Tipo.VACIO.equals(producto) ? "sin argumentos" : producto;
    }

    public String buscaTipoTS(String id, int linea) {
        Simbolo s = buscar(id);
        if (s == null) {
            error(linea, "El identificador '" + id + "' no esta declarado");
            return Tipo.ERROR;
        }
        return s.tipo;
    }

    public String declaracion(String id, String tipo, int linea) {
        TablaSimbolos ambito = (tsl != null) ? tsl : tsg;
        if (ambito.existe(id)) {
            error(linea, "El identificador '" + id + "' ya esta declarado en este ambito");
            return Tipo.ERROR;
        }
        ambito.insertarVariable(id, tipo);
        return Tipo.OK;
    }

    public void crearTSL() {
        tsl = new TablaSimbolos(++numTablas);
    }

    public Atributos parametro(String id, String tipo, Atributos resto, int linea) {
        String t = Tipo.OK;
        if (tsl.existe(id)) {
            error(linea, "El parametro '" + id + "' esta duplicado");
            t = Tipo.ERROR;
        } else {
            tsl.insertarVariable(id, tipo);
        }
        if (Tipo.ERROR.equals(resto.tipo)) t = Tipo.ERROR;
        return Atributos.params(t, Tipo.producto(tipo, resto.tipoValor));
    }

    public void anadirTipoFuncion(String nombre, String params, String retorno, int linea) {
        if (tsg.existe(nombre)) {
            error(linea, "El identificador '" + nombre + "' ya esta declarado");
        } else {
            tsg.insertarFuncion(nombre, params, retorno);
        }
    }

    public String finalizarFuncion(String nombre, Atributos params, Atributos cuerpo, String retorno, int linea) {
        String esperado = Tipo.VOID.equals(retorno) ? Tipo.VACIO : retorno;
        boolean retOk = cuerpo.tipoRet.equals(esperado);
        if (Tipo.OK.equals(cuerpo.tipo) && !retOk) {     // si el cuerpo ya tenia errores, estan informados
            if (Tipo.VACIO.equals(cuerpo.tipoRet)) {
                error(linea, "La funcion '" + nombre + "' debe devolver " + retorno + " pero no tiene ningun return con valor");
            } else if (Tipo.VOID.equals(retorno)) {
                error(linea, "La funcion '" + nombre + "' es void pero un return devuelve " + cuerpo.tipoRet);
            } else {
                error(linea, "La funcion '" + nombre + "' devuelve " + cuerpo.tipoRet + " pero se declaro " + retorno);
            }
        }
        tablasLocales.append(tsl.volcar());
        tsl = null;
        return (Tipo.OK.equals(cuerpo.tipo) && retOk && Tipo.OK.equals(params.tipo)) ? Tipo.OK : Tipo.ERROR;
    }

    public String atribLlamada(String tipoExpr, String tipoResto) {
        if (Tipo.ERROR.equals(tipoExpr) || Tipo.ERROR.equals(tipoResto)) return Tipo.ERROR;
        return Tipo.producto(tipoExpr, tipoResto);
    }

    public String llamada(String id, String tipoArgs, int linea) {
        Simbolo f = buscar(id);
        if (f == null) {
            error(linea, "La funcion '" + id + "' no esta declarada");
            return Tipo.ERROR;
        }
        if (!f.esFuncion()) {
            error(linea, "'" + id + "' no es una funcion");
            return Tipo.ERROR;
        }
        if (Tipo.ERROR.equals(tipoArgs)) return Tipo.ERROR;
        if (!f.params.equals(tipoArgs)) {
            error(linea, "Llamada a '" + id + "': se esperaba (" + mostrar(f.params)
                    + ") y se recibe (" + mostrar(tipoArgs) + ")");
            return Tipo.ERROR;
        }
        return f.retorno;
    }

    public String llamadaSentencia(String id, String tipoArgs, int linea) {
        return Tipo.ERROR.equals(llamada(id, tipoArgs, linea)) ? Tipo.ERROR : Tipo.OK;
    }
  
    public String asignacion(String id, String tipoExpr, int linea) {
        String tipoId = buscaTipoTS(id, linea);
        if (Tipo.ERROR.equals(tipoId) || Tipo.ERROR.equals(tipoExpr)) return Tipo.ERROR;
        if (Tipo.FUNCION.equals(tipoId)) {
            error(linea, "No se puede asignar a la funcion '" + id + "'");
            return Tipo.ERROR;
        }
        if (tipoId.equals(tipoExpr)) return Tipo.OK;
        error(linea, "Asignacion incompatible: '" + id + "' es " + tipoId + " y la expresion es " + tipoExpr);
        return Tipo.ERROR;
    }

    public String echo(String tipoExpr, int linea) {
        if (Tipo.ERROR.equals(tipoExpr)) return Tipo.ERROR;
        if (Tipo.esEntradaSalida(tipoExpr)) return Tipo.OK;
        error(linea, "echo solo admite int, float o string (recibe " + tipoExpr + ")");
        return Tipo.ERROR;
    }

    public String prompt(String tipoArg, int linea) {
        if (Tipo.ERROR.equals(tipoArg)) return Tipo.ERROR;
        if (Tipo.esEntradaSalida(tipoArg)) return Tipo.OK;
        error(linea, "prompt solo admite variables int, float o string (la variable es " + tipoArg + ")");
        return Tipo.ERROR;
    }

    public Atributos sentReturn(Atributos r) {
        return new Atributos(Tipo.ERROR.equals(r.tipo) ? Tipo.ERROR : Tipo.OK, r.tipoRet);
    }

    public Atributos sentIf(String tipoExpr, Atributos s1, int linea) {
        if (!Tipo.ERROR.equals(tipoExpr) && !Tipo.LOGICO.equals(tipoExpr)) {
            error(linea, "La condicion del if debe ser boolean (es " + tipoExpr + ")");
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
            error(linea, "Los operandos de la condicion deben ser boolean (hay un " + operando + ")");
        }
    }

    public String exAsignLogico(String exAnd, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exAnd;
        if (Tipo.ERROR.equals(exAnd) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exAnd) && Tipo.LOGICO.equals(resto)) return Tipo.LOGICO;
        error(linea, "El operador |= requiere operandos boolean (recibe " + exAnd + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exAsignLogico_(String exAsignLogico, int linea) {
        if (Tipo.ERROR.equals(exAsignLogico)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exAsignLogico)) return Tipo.LOGICO;
        error(linea, "El operador |= requiere operandos boolean (el derecho es " + exAsignLogico + ")");
        return Tipo.ERROR;
    }

    public String exAnd(String exMayor, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exMayor;
        if (Tipo.ERROR.equals(exMayor) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exMayor) && Tipo.LOGICO.equals(resto)) return Tipo.LOGICO;
        error(linea, "El operador && requiere operandos boolean (recibe " + exMayor + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exAnd_(String exMayor, String resto, int linea) {
        if (Tipo.ERROR.equals(exMayor) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (Tipo.LOGICO.equals(exMayor) && (Tipo.LOGICO.equals(resto) || Tipo.VACIO.equals(resto))) return Tipo.LOGICO;
        error(linea, "El operador && requiere operandos boolean (hay un "
                + (Tipo.LOGICO.equals(exMayor) ? resto : exMayor) + ")");
        return Tipo.ERROR;
    }

    public String exMayor(String exMenos, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exMenos;
        if (Tipo.ERROR.equals(exMenos) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (exMenos.equals(resto)) return Tipo.LOGICO;
        error(linea, "El operador > requiere dos operandos del mismo tipo int o float (recibe "
                + exMenos + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exMayor_(String exMenos, String resto, int linea) {
        if (Tipo.ERROR.equals(exMenos) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (!Tipo.VACIO.equals(resto)) {
            error(linea, "El operador > no se puede encadenar");
            return Tipo.ERROR;
        }
        if (Tipo.esNumerico(exMenos)) return exMenos;
        error(linea, "El operador > requiere operandos int o float (hay un " + exMenos + ")");
        return Tipo.ERROR;
    }

    public String exMenos(String exFinal, String resto, int linea) {
        if (Tipo.VACIO.equals(resto)) return exFinal;
        if (Tipo.ERROR.equals(exFinal) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (exFinal.equals(resto)) return exFinal;
        error(linea, "El operador - requiere dos operandos del mismo tipo int o float (recibe "
                + exFinal + " y " + resto + ")");
        return Tipo.ERROR;
    }

    public String exMenos_(String exFinal, String resto, int linea) {
        if (Tipo.ERROR.equals(exFinal) || Tipo.ERROR.equals(resto)) return Tipo.ERROR;
        if (!Tipo.esNumerico(exFinal)) {
            error(linea, "El operador - requiere operandos int o float (hay un " + exFinal + ")");
            return Tipo.ERROR;
        }
        if (Tipo.VACIO.equals(resto) || resto.equals(exFinal)) return exFinal;
        error(linea, "El operador - requiere operandos del mismo tipo (hay " + exFinal + " y " + resto + ")");
        return Tipo.ERROR;
    }
}
