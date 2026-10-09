package es.upm.fi.pdl.grupo17.tabla_simbolos;
import es.upm.fi.pdl.grupo17.App;
/*La idea de este archivo es que la tabla de palabras reservadas se cree por separado 
(por modularidad, principio de programacion), y facilitar la creacion de la tabla de simbolos,y para evitar 
codigo duplicado
*/

import es.upm.fi.pdl.grupo17.tabla_simbolos.tslib.TS_Gestor;

public class TSMain {
    static final TS_Gestor gestor = new TS_Gestor("tabla_simbolos.txt");

    public TSMain(){
        //Estas 2 tablas son obligatorias, la tabla temporal por funcion se creara una funcion
        gestor.createTPalabrasReservadas();
        gestor.createTSGlobal();

        int pos = gestor.addEntradaTPalabrasReservadas(null);
        //TODO NO TERMINADO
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
        gestor.setValorAtributoEnt(pos, "Despl", desplazamiento);
        if(numParam != null)gestor.setValorAtributoEnt(pos, "NumParam", numParam);
        if(tipoParam != null)gestor.setValorAtributoLista(pos, "TipoParam", tipoParam);
        if(tipoDev != null)gestor.setValorAtributoCad(pos, "TipoDev", tipoDev);
        if(etiq != null)gestor.setValorAtributoCad(pos, "Etiq", etiq);
    }

    //No hay setters, las filas una vez creadas son fijas(segun la documentacion de tslib)
}
