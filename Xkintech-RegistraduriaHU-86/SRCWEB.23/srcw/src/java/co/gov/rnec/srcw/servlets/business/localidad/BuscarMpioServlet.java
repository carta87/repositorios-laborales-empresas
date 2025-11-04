/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.servlets.business.localidad;

import co.gov.rnec.srcw.view.logistica.VCLocalidad;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * Servlet usado para construir de forma dinamica un combo de selección de municipios.
 * <br>
 * Fecha de Creación: 18/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class BuscarMpioServlet extends HttpServlet {
   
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
                String nombre = (request.getParameter("nombrefrm") != null ? request.getParameter("nombrefrm") : "");
                String pais = (request.getParameter("pais") != null ? request.getParameter("pais") : "");
                String dpto = (request.getParameter("dpto") != null ? request.getParameter("dpto") : "");
                String orden = (request.getParameter("orden") != null && 
                        !request.getParameter("orden").isEmpty() && 
                        request.getParameter("orden").matches("\\d+") ? request.getParameter("orden") : "0");
                String seleccionado = (request.getParameter("seleccionado") != null && 
                        !request.getParameter("seleccionado").isEmpty() && 
                        request.getParameter("seleccionado").matches("\\d+") ? request.getParameter("seleccionado") : "0");
                
                VCLocalidad localidad = new VCLocalidad();
                out.println("M@@@" + localidad.getMunicipioHtml(nombre, Integer.parseInt(orden), 
                        Integer.parseInt(pais), Short.parseShort(dpto), Integer.parseInt(seleccionado)));
            } else {
                //response.sendRedirect("index.jsp");
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", new Locale("ES"));
                out.print("S@@@" + mensajesError.getString("sesion.error.invalida"));
            }
        } catch (Exception e) {
            System.out.println(new Date() + " - SRCW - Error al buscar los departamentos: " + e.getMessage());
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
