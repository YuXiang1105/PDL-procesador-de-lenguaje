package es.upm.fi.pdl.grupo17.analizador_sintactico.first_follow;

import java.util.Set;
import es.upm.fi.pdl.grupo17.analizador_lexico.Lista_tokens;

//Clase para los follows necesarios para la gramatica
//Sobre todo si hay algo estilo NO_TERMINAL->lambda, que usa unicamente el follow
public class Follows {

    public static final Set<String> SENTSIMPLE_FOLLOW() {
        return Set.of(Lista_tokens.puntoComa);
    }
    public static final Set<String> ATRIBLLAMADAFUNCIONFOLLOW() {
        return Set.of(Lista_tokens.parentesisC);
    }

    public static final Set<String> RESTOATRIBLLAMADAFUNCIONFOLLOW() {
        return Set.of(Lista_tokens.parentesisC);
    }

    public static final Set<String> EXASIGNLOGICO_FOLLOW() {
        return Set.of(Lista_tokens.parentesisC,Lista_tokens.coma,Lista_tokens.puntoComa);
    }

    public static final Set<String> EXAND_FOLLOW() {
        return Set.of(Lista_tokens.parentesisC, Lista_tokens.coma, Lista_tokens.puntoComa, Lista_tokens.asignLogico);
    }

    public static final Set<String> EXMAYOR_FOLLOW() {
        return Set.of(Lista_tokens.and, Lista_tokens.parentesisC, Lista_tokens.coma, Lista_tokens.puntoComa,Lista_tokens.asignLogico);
    }

    public static final Set<String> EXMENOS_FOLLOW() {
        return Set.of(Lista_tokens.and, Lista_tokens.parentesisC, Lista_tokens.coma, Lista_tokens.puntoComa,Lista_tokens.mayor, Lista_tokens.asignLogico);
    }
    public static final Set<String> EXFINAL_FOLLOW() {
        return Set.of(Lista_tokens.and, Lista_tokens.parentesisC, Lista_tokens.coma, Lista_tokens.resta,Lista_tokens.puntoComa, Lista_tokens.mayor, Lista_tokens.asignLogico);
    }

    public static final Set<String> RESTOCONDICIONFOLLOW() {
        return Set.of(Lista_tokens.parentesisC);
    }

    public static final Set<String> ATRIBDECLARACIONFUNCIONFOLLOW() {
        return Set.of(Lista_tokens.parentesisC);
    }
    public static final Set<String> RESTOATRIBDECLARACIONFUNCIONFOLLOW() {
        return Set.of(Lista_tokens.parentesisC);
    }

    public static final Set<String> CUERPOFOLLOW() {
        return Set.of(Lista_tokens.llaveC);
    }
}
