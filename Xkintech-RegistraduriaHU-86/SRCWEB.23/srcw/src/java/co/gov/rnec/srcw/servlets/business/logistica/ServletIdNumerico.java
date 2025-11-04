/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.logistica;

import co.gov.rnec.srcw.view.logistica.VCRCGeneral;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Usado para validar si el número de documento de identidad correspondiente a 
 * una clase de documento solo acepta números o no.
 * 
 * @author IDSYSTEM
 */
public class ServletIdNumerico extends HttpServlet {

    /**
     * Processes requests for both HTTP
     * <code>GET</code> and
     * <code>POST</code> methods.
     *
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
            HttpSession sesion = request.getSession(false);
            Locale currentLocale = new Locale("ES");
            
            if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(sesion.getAttribute("language").toString());
            }
            
            VCRCGeneral control = new VCRCGeneral();
            control.setLocale(currentLocale);
            
            String mensaje = "";
            Boolean res = control.validarNumDocNumerico(request.getParameter("clase"), 
                    request.getParameter("dato"), request.getParameter("imp"));
            
            if (!res) {
                mensaje = control.getMsgRespuesta();
            }
            
            out.print(res + "@@@" + mensaje);
        } finally {            
            out.close();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP
     * <code>GET</code> method.
     *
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
     * Handles the HTTP
     * <code>POST</code> method.
     *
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
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>
}
