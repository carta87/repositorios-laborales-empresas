/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.io.IOException;
import java.util.Arrays;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author Camilo
 */
public class DynamicPdfServlet extends HttpServlet {

    private final String ATRIBUTO_SESION_BYTES_PDF = PropertyGetter.getConfigProperty("ATRIBUTO_SESION_BYTES_PDF");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        byte[] content = (byte[]) request.getSession().getAttribute(ATRIBUTO_SESION_BYTES_PDF);
        if (content != null && content.length > 0) {
            response.setContentType("application/pdf");
            response.setContentLength(content.length);
            response.getOutputStream().write(content);
        } else {
            byte[] content2 = new byte[800];
            Arrays.fill(content2, (byte) 0);
            response.setContentType("application/pdf");
            response.setContentLength(content2.length);
            response.getOutputStream().write(content2);
        }
    }
}
