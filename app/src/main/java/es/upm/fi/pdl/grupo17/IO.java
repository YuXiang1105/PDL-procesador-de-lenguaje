package es.upm.fi.pdl.grupo17;
import java.io.FileInputStream;
import java.io.IOException;

public class IO {

    // Lee el archivo entrante, se decidio poner aparte para mayor limpieza d codigo
    public static String leerArchivo(String ruta) throws IOException {
            FileInputStream input = new FileInputStream(ruta);
            String res = "";
            int comprobador = 0;
            while((comprobador = input.read()) != -1){
                res += (char)comprobador;
            }
            input.close();
            return res;
}



}