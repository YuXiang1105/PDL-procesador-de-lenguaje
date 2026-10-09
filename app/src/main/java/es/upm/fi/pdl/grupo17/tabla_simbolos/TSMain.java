package es.upm.fi.pdl.grupo17.tabla_simbolos;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;
/*La idea de este archivo es que la tabla de palabras reservadas se cree por separado 
(por modularidad, principio de programacion), y facilitar la creacion de la tabla de simbolos,y para evitar 
codigo duplicado
*/

import es.upm.fi.pdl.grupo17.tabla_simbolos.tslib.TS_Gestor;

public class TSMain {
    //EL RESTO DE FUNCIONES, CREAR TABLA LOCAL, BORRAR TABLAS, ETC SE HARAN FUERA DE AQUI
    public static final TS_Gestor gestor = new TS_Gestor("tabla_simbolos.txt");

    // He encontrado esto y se ejecuta la primera vez que se llama a uno de los metodos
    static{

        //Crear los atributos de la TS
        gestor.createAtributo("Despl",TS_Gestor.DescripcionAtributo.DIR,TS_Gestor.TipoDatoAtributo.ENTERO);
        gestor.createAtributo("NumParam",TS_Gestor.DescripcionAtributo.NUM_PARAM, TS_Gestor.TipoDatoAtributo.ENTERO);
        gestor.createAtributo("TipoParam",TS_Gestor.DescripcionAtributo.TIPO_PARAM,TS_Gestor.TipoDatoAtributo.LISTA);
        gestor.createAtributo("TipoDev",TS_Gestor.DescripcionAtributo.TIPO_RET,TS_Gestor.TipoDatoAtributo.CADENA);
        gestor.createAtributo("Etiq",TS_Gestor.DescripcionAtributo.ETIQUETA,TS_Gestor.TipoDatoAtributo.CADENA);

        //Estas 2 tablas son obligatorias, la tabla temporal por funcion se creara una funcion
        gestor.createTPalabrasReservadas();

        //Se añaden las palabras reservadas a la tabla de palabras reservadas antes de todo
        for (String palabra_reservada : Lista_tokens.getPalabrasReservadas()){
            gestor.addEntradaTPalabrasReservadas(palabra_reservada);
        }

        gestor.createTSGlobal(); //el gestor falla en crear la tabla global si no se ha creado la tabla de PR, por eso este orden

    }

    /*
    Lexema, tipo y deplazamiento son obligatorios, el resto no
    Si no se quiere poner un atributo, poner como null
     */

    // SE APLICA PARA AMBAS FUNCIONES, hacen lo mismo, uno para una tabla local y la otra para
    public static void rellenarLexemaTSGlobal(String lexema, String tipo, Integer desplazamiento, 
    Integer numParam, String[] tipoParam, String tipoDev, String etiq) {
        int pos = gestor.addEntradaTSGlobal(lexema);
        rellenarAtributos(pos, tipo, desplazamiento, numParam, tipoParam, tipoDev, etiq);
    }

    public static void rellenarLexemaTSLocal(String lexema, String tipo, Integer desplazamiento, 
    Integer numParam, String[] tipoParam, String tipoDev, String etiq) {
        int pos = gestor.addEntradaTSLocal(lexema);
        rellenarAtributos(pos, tipo, desplazamiento, numParam, tipoParam, tipoDev, etiq);
        
    }
    
    //funcion auxiliar para evitar codigo duplicdo
    private static void rellenarAtributos(int pos, String tipo, Integer desplazamiento, 
    Integer numParam, String[] tipoParam, String tipoDev, String etiq){

        gestor.setTipo(pos,  tipo);
       //TODO LINEA COMPORBADORA, BORRAR EN VERSION FINAL, ESTO SE IMPRIME SI DESPL ES NULL O LA TABLA NO EXISTE
        if (pos == 0 || desplazamiento == null){
            System.out.println("LA TABLA NO EXISTE O EL DESPLAZAMIENTO ES NULL");
        }
        gestor.setValorAtributoEnt(pos, "Despl", desplazamiento);
        if(numParam != null)gestor.setValorAtributoEnt(pos, "NumParam", numParam);
        if(tipoParam != null)gestor.setValorAtributoLista(pos, "TipoParam", tipoParam);
        if(tipoDev != null)gestor.setValorAtributoCad(pos, "TipoDev", tipoDev);
        if(etiq != null)gestor.setValorAtributoCad(pos, "Etiq", etiq);
    }

    //No hay setters, las filas una vez creadas son fijas(segun la documentacion de tslib)
}
