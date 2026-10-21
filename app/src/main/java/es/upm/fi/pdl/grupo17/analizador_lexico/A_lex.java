package es.upm.fi.pdl.grupo17.analizador_lexico;

import es.upm.fi.pdl.grupo17.tabla_simbolos.TSMain;

public class A_lex {
    private int estado;
    private final int LIMITE = 25;
    private int linea;
    private int columna;
    private int contadorTexto;
    private int car;
    private String archivo;

    //para ver si meto en global o local miro primero, si ha aparecido function, meto el siguiente id en la tabla global
    //el resto la logica no se puede hacer aun
    boolean haAparecidoFunction = false;
    boolean estoyEnFuncion = false;

    // HE DECIDIDO QUE LAS ACCIONES G1,G2,...,GK NO VAN A SER FUNCIONES, TODAS ESAS
    // SE VAN A COMENTAR PARA ACLARAR

    //NO HAN DADO LA GESTION DE ERRORES AUN, CAMBIAR LOS PRINTS LUEGO
    public A_lex() {
// vacio ya que vamos a limpiar el analizador lexico cada vez que entra un texto (no tengo muy seguro 
//como funciona un ejecutable asi, por lo que limpiare a cada texto nuevo)
    }

        //limpiamos el A.lex
    public void iniciarALEX(String archivo) {
        this.archivo = archivo;
        contadorTexto = 0;
        linea = 1;
        columna = 1;
        car = leer();
    }

    // Se retorna el token correspondiente, null si da un fallo
    public Token sacarToken() {
        double digitoRes = 0; // empiza a 0 el digito a devolver, puede no usarse
        String cadenaRes = ""; // mismo caso para la secuencia de caracteres a devolver
        int contadorMultiplicarDigito = 1;
        estado = 0;
        int lineaT = 1; //guardo la posicion del token al principio, linea
        int columnaT = 1; // y columna


        while (estado <= LIMITE) {

            switch (estado) {
                case 0:
                    //la pos del caracter actual pq leer ya a avanzado la columna
                    lineaT = linea;
                    columnaT = columna - 1;
                    switch (car) {
                        case ' ':
                            car = leer();
                            estado = 0;
                            break;

                        case '/': // comentario con //
                            car = leer();
                            estado = 14;
                            break;

                        case '|': // |=
                            car = leer();
                            estado = 12;
                            break;

                        case '\'': // si pones ''' da error, busque y hay que poner \'
                            car = leer();
                            estado = 8;
                            break;

                        case '&':
                            car = leer();
                            estado = 10;
                            break;

                        case '=':
                            car = leer();
                            estado = 16;
                            break;

                        case '(':
                            car = leer();
                            estado = 17;
                            break;

                        case ')':
                            car = leer();
                            estado = 18;
                            break;

                        case '{':
                            car = leer();
                            estado = 19;
                            break;

                        case '}':
                            car = leer();
                            estado = 20;
                            break;

                        case '-':
                            car = leer();
                            estado = 21;
                            break;

                        case '>':
                            car = leer();
                            estado = 22;
                            break;

                        case ',':
                            car = leer();
                            estado = 23;
                            break;

                        case ';':
                            car = leer();
                            estado = 24;
                            break;

                        case -1:
                            // no leemos con un eof
                            estado = 25;
                            break;

                        case '\n':
                            car = leer();
                            estado = 0;
                            break;

                        case '\t':
                            car = leer();
                            estado = 0;
                            break;

                        case '\r':
                            car = leer();
                            estado = 0;
                            break;

                        default:
                            if (Character.isLetter(car) || car == '_') {
                                cadenaRes = cadenaRes + (char) car;
                                car = leer();
                                estado = 1;
                            } else if (car >= '0' && car <= '9') {
                                digitoRes = car - '0'; //comparamos numeros en string, estan entre 0 y 9, pero no son 0 y 9 en su formato char
                                car = leer();
                                estado = 3;
                            } else {
                                System.err.println("ERROR EN EL CARACTER:" + (char) car + ", LINEA:" + lineaT + ", COLUMNA: " + columnaT);
                                car = leer(); //saltamos el caracter erróneo
                                return null;
                            }
                    } // FIn del switch dentro del swtich, pongo este comentario para no perderme
                    break;

                case 1:
                    if (Character.isLetter(car) || (car >= '0' && car <= '9') || car == '_') {
                        cadenaRes = cadenaRes + (char) car;
                        car = leer();
                        estado = 1;
                    } else {
                        estado = 2;
                    }
                    break;

                case 2: //COMPROBAR PALABRA RESERVADA
                    if (palabraReservada(cadenaRes) != null) {//si es reservada
                        return new Token(palabraReservada(cadenaRes), null, lineaT, columnaT);
                    } else {//si no es reservada
                    int auxID = TSMain.buscar(cadenaRes);


                    //TODO NO SE COMPRUEBAN DONDE ESTAN LOS ID DE LA TSLOCAL, NO SABEMOS COMO SIN EL SEMANTICO (eso creo)
                    //LA TABLA DE SIMBOLOS ES PROVISIONAL, ESTO TAMBIEN ES PROVIISONAL, SOLO PARA QUE EN LA PRUEBA DE 
                    //A.LEX DE DRACO VAYA, COMO DIJE, NO SABEMOS QUE PONER EN LA LOCAL PORQUE NO SABEMOS DONDE EMPIEZA
                    //NI ACABA LA FUNCION, ASI QUE COMO DIJE, SOLO PONGO ESTO PARA QUE ME ESCUPA UN OUTPUT EL CODIGO

                        if (auxID == 0) {
                            int resIDTOKEN = TSMain.insertarGlobal(cadenaRes);
                            return new Token(Lista_tokens.id, resIDTOKEN, lineaT, columnaT);
                        } else {
                            return new Token(Lista_tokens.id, auxID, lineaT, columnaT);
                        }
                    }

                case 3:
                    if (car >= '0' && car <= '9') {
                        contadorMultiplicarDigito = car - '0';
                        digitoRes = digitoRes * 10 + contadorMultiplicarDigito;
                        car = leer();
                        estado = 3;
                    } else if (car == '.') {
                        car = leer();
                        estado = 4;
                    } else {
                        estado = 7;
                    }
                    break;

                case 4:
                    if (car >= '0' && car <= '9') {

                        contadorMultiplicarDigito = 1;
                        digitoRes = digitoRes + (car-'0') / 10.0;
                        car = leer();
                        estado = 5;
                    } else {
                        System.err.println("El Número real no tiene decimales después del punto en la linea y columna:"
                                + lineaT + "," + columnaT);
                        return null;
                    }
                    break;

                case 5:
                    if (car >= '0'&& car <= '9') {
                        contadorMultiplicarDigito++;
                        digitoRes = digitoRes + (car-'0') / Math.pow(10, contadorMultiplicarDigito); //es el exponnte elevado, se usa otra vez despues
                        car = leer();
                        estado = 5;
                    } else {
                        estado = 6;
                    }
                    break;

                case 6:
                    if (digitoRes<=117549436.0) {
                        return new Token(Lista_tokens.cteFloat, digitoRes, lineaT, columnaT);
                    } else {
                        System.err.println("El número real está fuera de rango en la linea y columna:" + lineaT + "," + columnaT); //Error 3
                        return null;
                    }


                case 7:
                    if (digitoRes <= 32767) {
                        return new Token(Lista_tokens.cteInt, (int) digitoRes, lineaT, columnaT);
                    } else {
                        System.err.println("El número entero está fuera de rango en la linea y columna:" + lineaT + "," + columnaT);//Error 2
                        return null;
                    }

                case 8:
                    while (car != '\'') {
                        if(car == -1){
                            System.err.println("No se ha cerrado correctamente la cadena en la linea y columna:" + lineaT + "," + columnaT); //Error 10
                            return null;
                        }else if(car == '\n'){
                        System.err.println("No se ha cerrado correctamente la cadena en la linea y columna:" + lineaT + "," + columnaT); //Error 10
                    return null;    
                        }
                        //G
                        cadenaRes = cadenaRes + (char)car;
                        car = leer();
                        estado = 8;
                    }
                    estado = 9;
                    break;

                case 9:
                    car = leer(); //
                    if(cadenaRes.length()>64){ //máximo 64 caracteres
                    System.err.println("La cadena supera los 64 carácteres en la linea y la columna" + lineaT + "," + columnaT); //Er
                    return null;
                    }
                    else{
                    return new Token(Lista_tokens.cteCadena, cadenaRes, lineaT, columnaT);   
                    }

                case 10:
                    if(car == '&'){
                        car = leer();
                        estado = 11;
                    }else{
                        //error
                        System.err.println("Hay un único &, && incompleto en la linea y columna:" + lineaT + "," + columnaT);
                        return null;
                    }
                    break;

                case 11:
                    return new Token(Lista_tokens.and, null, lineaT, columnaT);

                case 12:
                    if(car == '='){
                        car = leer();
                        estado = 13;
                    }else{
                        System.err.println("|= incompleton en la linea y columna:" + lineaT + "," + columnaT);
                        return null;
                    }
                    break;

                case 13:
                    return new Token(Lista_tokens.asignLogico, null, lineaT, columnaT);

                case 14:
                    if(car == '/'){
                        car = leer();
                        estado = 15;
                    }else{
                         System.err.println("Hay un único /, // incompleto (el lenguaje tiene la resta, no la división, como operador aritmético." +
                            "El fallo está en la linea y columna:" + lineaT + "," + columnaT); //Error 7
                    return  null;
                        }
                    break;
                case 15:
                   while (car != '\n' && car != -1) {
                    car = leer();
                    }
                    if (car=='\n') {
                        car=leer();
                        estado=0;
                    } else {
                        estado=25;
                    }
                    break;
                case 16:
                    return new Token(Lista_tokens.igual, null, lineaT, columnaT);

                case 17:
                    return new Token(Lista_tokens.parentesisA, null, lineaT, columnaT);

                case 18:
                    return new Token(Lista_tokens.parentesisC, null, lineaT, columnaT);

                case 19:
                    return new Token(Lista_tokens.llaveA, null, lineaT, columnaT);

                case 20:
                    return new Token(Lista_tokens.llaveC, null, lineaT, columnaT);

                case 21:

                    return new Token(Lista_tokens.resta, null, lineaT, columnaT);

                case 22:
                    return new Token(Lista_tokens.mayor, null, lineaT, columnaT);

                case 23:
                    return new Token(Lista_tokens.coma, null, lineaT, columnaT);

                case 24:
                    return new Token(Lista_tokens.puntoComa, null, lineaT, columnaT); // G13

                case 25:
                    return new Token(Lista_tokens.EOF, null, lineaT, columnaT);
                default:// G16
                    System.err.println(
                            "ERROR EN EL CARACTER:" + (char) car + ", LINEA:" + lineaT + ", COLUMNA: " + columnaT);
                    return null; // salimos de la funcion, esto es provisional (o no, veremos dependiendo del
                                 // a.semantico

            }
        }

        return null; // si llega aqui, algo esta mal, lo pongo igual por seguridad
    }

    //Método para ver si la palabra que tengo es reservada, case 2
    private String palabraReservada(String lexema) {
        for (String palabra : Lista_tokens.getPalabrasReservadas()) {
            if (palabra.equals(lexema)) { //do es reservada pero DO o Do no
                return palabra;
            }
        }
        return null;
    }

    // he decidido devolver int para poder representar el EOF y el \n de una forma
    // mas comoda
    private int leer() {
        if (contadorTexto >= archivo.length()) {
            return -1; // caso EOF
        }

        int res = archivo.charAt(contadorTexto);
        if (res == '\n') {
            contadorTexto++;
            columna = 1;
            linea++;
            return res;
        } else {
            contadorTexto++;
            columna++;
            return res;
        }
    }

}
