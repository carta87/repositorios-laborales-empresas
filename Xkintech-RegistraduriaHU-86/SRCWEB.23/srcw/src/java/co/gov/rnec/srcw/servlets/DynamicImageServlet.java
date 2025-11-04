/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author CamiloR
 */
public class DynamicImageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String rutaSt = request.getParameter("ruta");
            if (rutaSt != null) {
                File dumpFile = new File(rutaSt);
                if (dumpFile.exists()) {
                    //String contenido = new Scanner(dumpFile).useDelimiter("\\Z").next();
                    String posIniSt = request.getParameter("posIni");
                    String longiSt = request.getParameter("longi");

                    if (posIniSt != null && longiSt != null && !posIniSt.isEmpty() && !longiSt.isEmpty()) {
                        int posInicial = Integer.parseInt(posIniSt);
                        int longitud = Integer.parseInt(longiSt);

                        if (longitud > 0) {
                            FileInputStream fis = new FileInputStream(dumpFile);
                            BufferedInputStream inputStream = new BufferedInputStream(fis);
                            byte[] fileBytes = new byte[(int) dumpFile.length()];
                            inputStream.read(fileBytes);
                            inputStream.close();

                            byte[] bytesImage = Arrays.copyOfRange(fileBytes, posInicial - 1, posInicial + longitud - 1);

                        //byte[] bytesImage = hexStringToByteArray(contenido.substring(posInicial, longitud + posInicial));
                            // Write image contents to response.
                            response.getOutputStream().write(bytesImage);
                        }

                    }
                } else {
                    Logger.getLogger(DynamicImageServlet.class.getName()).log(Level.SEVERE, "El archivo {0} no existe", rutaSt);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     *
     * Convertir a imagen Tomado de:
     * http://stackoverflow.com/questions/140131/convert-a-string-representation-of-a-hex-dump-to-a-byte-array-using-java
     *
     * @param s
     * @return
     */
    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
}
