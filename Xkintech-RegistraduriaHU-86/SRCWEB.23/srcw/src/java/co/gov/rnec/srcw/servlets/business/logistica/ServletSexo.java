/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.servlets.business.logistica;

import co.gov.rnec.srcw.view.logistica.VCAni;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * Usado para cargar el combo de selección de sexo.
 * <br>
 * Fecha de Creación: 27/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class ServletSexo extends HttpServlet {
   
    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");
        PrintWriter out = response.getWriter();
        
        try {
            if (request.getSession(true).getAttribute("login") != null) {
                Locale currentLocale;
                
                if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
                    currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
                } else {
                    currentLocale = new Locale("ES");
                }
                
                boolean habilitado = request.getParameter("habilitado") != null 
                        ? Boolean.parseBoolean(request.getParameter("habilitado")) : true;
                
                int orden = request.getParameter("orden") != null && request.getParameter("orden").matches("\\d+")
                        ? Integer.parseInt(request.getParameter("orden")) : 0;
                
                VCAni control = new VCAni();
                out.print(control.getSexoHtml(request.getParameter("nombre"), 
                                request.getParameter("seleccionado"), habilitado, currentLocale, orden));
            } else {
                response.sendRedirect("index.jsp");
            }
        } finally { 
            out.close();
        }
    } 

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** 
     * Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        processRequest(request, response);
    } 

    /** 
     * Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        processRequest(request, response);
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
