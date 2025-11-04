/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.servlets;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.model.Parametro;
import java.io.IOException;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * Servlet que se ejecuta al inicializar el sistema para cargar valores básicos de este.
 * <br>
 * Fecha de Creación: 16/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class InicioServlet extends HttpServlet {
   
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
        String link = "signin.jsp";
        
        boolean hayAviso = false;
        
        if (request.getSession(true).getAttribute("validado") != null) {
            String valido = request.getSession(true).getAttribute("validado").toString();
            
            if (valido.equals("SI")) {
                link = "main.jsp";
            }
        }
        
        /*
        ANIGenericController<Parametro> dao = new ANIGenericController<Parametro>(Parametro.class);
        Parametro paramAviso = dao.find(PropertyGetter.getIntegerProperty("ANI_PARAM_AVISO_ACTIVO"));
        
        if (paramAviso != null && PropertyGetter.getConfigProperty("ANI_PARAM_AVISO_ESTADO_ACTIVO").equalsIgnoreCase(paramAviso.getValor())) {
            if (request.getSession(true).getAttribute("avisoTitulo") != null) {
                request.getSession(true).removeAttribute("avisoTitulo");
                request.getSession(true).removeAttribute("avisoMensaje");
            } else {
                link = "aviso.jsp";
                
                String titulo;
                String mensaje;
                
                paramAviso = dao.find(PropertyGetter.getIntegerProperty("ANI_PARAM_AVISO_TITULO"));
                titulo = paramAviso.getValor();
                
                paramAviso = dao.find(PropertyGetter.getIntegerProperty("ANI_PARAM_AVISO_TEXTO"));
                mensaje = paramAviso.getValor();
                
                request.getSession(true).setAttribute("avisoTitulo", titulo);
                request.getSession(true).setAttribute("avisoMensaje", mensaje);
            }
        }
        */
        
        RequestDispatcher dispatcher = request.getRequestDispatcher(link);
        dispatcher.forward(request, response);
        //response.sendRedirect(link);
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
