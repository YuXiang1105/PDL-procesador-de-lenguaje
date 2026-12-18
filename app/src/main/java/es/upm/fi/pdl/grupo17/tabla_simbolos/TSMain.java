package es.upm.fi.pdl.grupo17.tabla_simbolos;

import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
import es.upm.fi.pdl.grupo17.tabla_simbolos.tslib.TS_Gestor;

/* La idea de este archivo es que la tabla de palabras reservadas se cree por separado
(por modularidad, principio de programacion), y facilitar la creacion de la tabla de simbolos,
y para evitar codigo duplicado. */

public class TSMain {
    // EL RESTO DE FUNCIONES, CREAR TABLA LOCAL, BORRAR TABLAS, ETC SE HARAN FUERA DE AQUI
    public static final TS_Gestor gestor = new TS_Gestor("tabla_simbolos.txt");
    private static boolean localAbierta = false; // la clase estatica lo declara inicialmente falso, pero para aclarar

    // He encontrado esto y se ejecuta la primera vez que se llama a uno de los metodos
    static {
        // Crear los atributos de la TS
        gestor.createAtributo("Despl", TS_Gestor.DescripcionAtributo.DIR, TS_Gestor.TipoDatoAtributo.ENTERO);
        gestor.createAtributo("NumParam", TS_Gestor.DescripcionAtributo.NUM_PARAM, TS_Gestor.TipoDatoAtributo.ENTERO);
        gestor.createAtributo("TipoParam", TS_Gestor.DescripcionAtributo.TIPO_PARAM, TS_Gestor.TipoDatoAtributo.LISTA);
        gestor.createAtributo("TipoDev", TS_Gestor.DescripcionAtributo.TIPO_RET, TS_Gestor.TipoDatoAtributo.CADENA);
        gestor.createAtributo("Etiq", TS_Gestor.DescripcionAtributo.ETIQUETA, TS_Gestor.TipoDatoAtributo.CADENA);

        // Estas 2 tablas son obligatorias, la tabla temporal por funcion se creara en cada funcion
        gestor.createTPalabrasReservadas();

        // Se añaden las palabras reservadas a la tabla de palabras reservadas antes de todo
        for (String palabra_reservada : Lista_tokens.getPalabrasReservadas()) {
            gestor.addEntradaTPalabrasReservadas(palabra_reservada);
        }

        gestor.createTSGlobal(); // el gestor falla en crear la tabla global si no se ha creado la tabla de PR, por eso este orden
    }

    // Devuelven la posicion si existe, 0 si no existe la tabla o si no existe
    public static int buscar(String lexema) { return gestor.getEntradaTS(lexema); }
    public static int buscarLocal(String lexema) { return gestor.getEntradaTSLocal(lexema); }

    // Dan 0 si ya existe en la tabla o no existe la tabla, sino devuelven la posicion en la que acaban
    public static int insertarGlobal(String lexema) { return gestor.addEntradaTSGlobal(lexema); }
    public static int insertarLocal(String lexema) { return gestor.addEntradaTSLocal(lexema); }

    /*
    Solo hay que crear uno para tanto la local como la global, si esta en la local es negativo, y si es de la global,
    es positivo, por lo que solo hay que crear 1 funcion
    */
    public static boolean rellenarAtributos(int pos, String tipo, Integer despl,
            Integer numParam, String[] tipoParam, String tipoDev, String etiq) {
        if (pos == 0) {
            return false;
        }
        if (tipo != null) gestor.setValorAtributoCad(pos, "Tipo", tipo);
        if (despl != null) gestor.setValorAtributoEnt(pos, "Despl", despl);
        if (numParam != null) gestor.setValorAtributoEnt(pos, "NumParam", numParam);
        if (tipoParam != null) gestor.setValorAtributoLista(pos, "TipoParam", tipoParam);
        if (tipoDev != null) gestor.setValorAtributoCad(pos, "TipoDev", tipoDev);
        if (etiq != null) gestor.setValorAtributoCad(pos, "Etiq", etiq);
        return true;
    }

    // FUNCIONES RESPECTO A TABLA LOCAL.
    // Si ya existe no hace nada
    public static void abrirLocal() {
        if (!localAbierta) {
            gestor.createTSLocal();
            localAbierta = true;
        }
    }

    // Solo se cierra si existe, si no existe no hace nada, escribe la tabla local en el txt de TS de salida
    public static void cerrarLocal() {
        if (localAbierta) {
            gestor.write(TS_Gestor.Tabla.LOCAL);
            gestor.destroy(TS_Gestor.Tabla.LOCAL);
            localAbierta = false;
        }
    }

    // NOTA: SE DEBE USAR cerrarLocal() ANTES DE USAR ESTE SI EXISTE LA TABLA.
    // Escribe en el archivo de output de TS y cierra las tablas, solo se debe usar 1 vez
    public static void cerrarYEscribirEnOutput() {
        cerrarLocal(); // no hace nada si no hay local
        gestor.write(TS_Gestor.Tabla.GLOBAL);
        gestor.destroy(TS_Gestor.Tabla.GLOBAL);
        gestor.destroy(TS_Gestor.Tabla.PALRES);
    }
}
