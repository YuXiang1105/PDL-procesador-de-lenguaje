package es.upm.fi.pdl.grupo17.analizador_semantico.excepcion_semantica;


public class ErrorSemanticoException extends RuntimeException {
    //uso runtimeexception (esta no se tiene que propagar) porque sino habria que propagarla, 
    //esta exceptcion se añadio bastante al final por lo que repropagar seria tedioso
}
