package es.upm.fi.pdl.grupo17.analizador_sintactico.first_follow;

import java.util.HashSet;
import java.util.Set;

public class First_Follow {

    //quita landa y une el first y el follow de los que tenia landa
    private static Set<String> unir(Set<String> first, Set<String> follow) {
        Set<String> res = new HashSet<>(first);
        res.remove("lambda");
        res.addAll(follow);
        return res;
    }

    /*
    NOTA: EL _ ES LA COMILLA EN LA GRAMATICA, TENGASE EN CUENTA
    Se ha separado a proposito el first y follow para que sea mas facil de leer, y sobre todo por si 
    se quiere hacer cambios
     */
    public static final Set<String> SFIRSTFOLLOW() {
        return First.SFIRST();
    }

    public static final Set<String> SENTSIMPLEFIRSTFOLLOW() {
        return First.SENTSIMPLEFIRST();
    }

    public static final Set<String> SENTSIMPLEIDFIRSTFOLLOW() {
        return First.SENTSIMPLEIDFIRST();
    }

    public static final Set<String> EXPRFIRSTFOLLOW() {
        return First.EXPRFIRST();
    }

    public static final Set<String> EXASIGNLOGICOFIRSTFOLLOW() {
        return First.EXASIGNLOGICOFIRST();
    }

    public static final Set<String> EXANDFIRSTFOLLOW() {
        return First.EXANDFIRST();
    }

    public static final Set<String> EXMAYORFIRSTFOLLOW() {
        return First.EXMAYORFIRST();
    }

    public static final Set<String> EXMENOSFIRSTFOLLOW() {
        return First.EXMENOSFIRST();
    }

    public static final Set<String> EXFINALFIRSTFOLLOW() {
        return First.EXFINALFIRST();
    }

    public static final Set<String> DECLARACIONFIRSTFOLLOW() {
        return First.DECLARACIONFIRST();
    }

    public static final Set<String> SENTCOMPFIRSTFOLLOW() {
        return First.SENTCOMPFIRST();
    }

    public static final Set<String> CONDICIONFIRSTFOLLOW() {
        return First.CONDICIONFIRST();
    }

    public static final Set<String> OPERANDOLOGFIRSTFOLLOW() {
        return First.OPERANDOLOGFIRST();
    }

    public static final Set<String> FUNCFIRSTFOLLOW() {
        return First.FUNCFIRST();
    }

    public static final Set<String> TIPOFIRSTFOLLOW() {
        return First.TIPOFIRST();
    }

    public static final Set<String> CUERPOFIRSTFOLLOW() {
        return unir(First.CUERPOFIRST(), Follows.CUERPOFOLLOW());
    }

    public static final Set<String> SENTSIMPLE_FIRSTFOLLOW() {
        return unir(First.SENTSIMPLE_FIRST(), Follows.SENTSIMPLE_FOLLOW());
    }

    public static final Set<String> ATRIBLLAMADAFUNCIONFIRSTFOLLOW() {
        return unir(First.ATRIBLLAMADAFUNCIONFIRST(), Follows.ATRIBLLAMADAFUNCIONFOLLOW());
    }

    public static final Set<String> RESTOATRIBLLAMADAFUNCIONFIRSTFOLLOW() {
        return unir(First.RESTOATRIBLLAMADAFUNCIONFIRST(), Follows.RESTOATRIBLLAMADAFUNCIONFOLLOW());
    }

    public static final Set<String> EXASIGNLOGICO_FIRSTFOLLOW() {
        return unir(First.EXASIGNLOGICO_FIRST(), Follows.EXASIGNLOGICO_FOLLOW());
    }

    public static final Set<String> EXAND_FIRSTFOLLOW() {
        return unir(First.EXAND_FIRST(), Follows.EXAND_FOLLOW());
    }

    public static final Set<String> ATRIBDECLARACIONFUNCIONFIRSTFOLLOW() {
        return unir(First.ATRIBDECLARACIONFUNCIONFIRST(), Follows.ATRIBDECLARACIONFUNCIONFOLLOW());
    }

    public static final Set<String> RESTOATRIBDECLARACIONFUNCIONFIRSTFOLLOW() {
        return unir(First.RESTOATRIBDECLARACIONFUNCIONFIRST(), Follows.RESTOATRIBDECLARACIONFUNCIONFOLLOW());
    }

    public static final Set<String> EXMAYOR_FIRSTFOLLOW() {
        return unir(First.EXMAYOR_FIRST(), Follows.EXMAYOR_FOLLOW());
    }

    public static final Set<String> EXMENOS_FIRSTFOLLOW() {
        return unir(First.EXMENOS_FIRST(), Follows.EXMENOS_FOLLOW());
    }

    public static final Set<String> EXFINAL_FIRSTFOLLOW() {
        return unir(First.EXFINAL_FIRST(), Follows.EXFINAL_FOLLOW());
    }

    public static final Set<String> RESTOCONDICIONFIRSTFOLLOW() {
        return unir(First.RESTOCONDICIONFIRST(), Follows.RESTOCONDICIONFOLLOW());
    }
}