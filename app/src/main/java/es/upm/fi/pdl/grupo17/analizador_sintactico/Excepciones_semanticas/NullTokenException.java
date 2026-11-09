package es.upm.fi.pdl.grupo17.analizador_sintactico.Excepciones_semanticas;

//NO ES GESTIONADOR POR EL GESTOR DE ERRORES, ESTO SOLO SALTA SI EL LEXICO ES NULO
//LO USO PARA SALIR DE LA FUNCION PRINCIPAL Y DEVOLVER NULO SIN IMPRIMIR NADA (EL LEXICO YA HA IMPRESO EL ERROR)
public class NullTokenException  extends Exception {
}
