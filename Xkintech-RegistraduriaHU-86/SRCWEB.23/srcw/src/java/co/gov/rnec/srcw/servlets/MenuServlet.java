/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.servlets;

import co.gov.rnec.srcw.business.administrator.Menu;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * <p>
 * Servlet encargado de cargar 
 * <br>
 * Fecha de Creación: 8/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class MenuServlet extends HttpServlet {
   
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
            HttpSession session = request.getSession(true);
            
            int grupo = 0;
            
            try {
                grupo = Integer.parseInt(session.getAttribute("idgrupo").toString());
            } catch (Exception e) {
                
            }
            
            if (session.getAttribute("validado") != null && grupo > 0) {
                Locale currentLocale;
                
                if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
                    currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
                } else {
                    currentLocale = new Locale("ES");
                }
                
                String url = request.getRequestURL().toString().replace(request.getServletPath(), "/");
                
                Menu menu = new Menu(url);
                //out.println(menu.getHtmlMenu(String.valueOf(grupo), currentLocale));
            }
        } catch (Exception e) {
            System.out.println(new Date() + " - SRCW - Error al cargar el menú: " + e.getMessage());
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
