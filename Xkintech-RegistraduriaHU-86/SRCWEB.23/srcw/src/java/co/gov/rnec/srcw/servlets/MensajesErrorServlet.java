/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.MessageFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * <p>
 * Servlet encargado de buscar el texto indicado por una llave recibida en el archivo de idioma.
 * <br>
 * Fecha de Creación: 10/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class MensajesErrorServlet extends HttpServlet {
   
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
        
        Locale currentLocale = new Locale("ES");
        
        boolean sinSesion = false;
        
        HttpSession sesion = request.getSession(false);
            
        if (null == sesion 
                || sesion.getAttribute("login") == null 
                || sesion.getAttribute("login").toString().isEmpty()) {
            sinSesion = true;
        }
        
        try {
            if (sinSesion) {
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                out.print(mensajesError.getString("sesion.error.invalida"));
            } else {
                if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
                    currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
                }
                
                String modulo = request.getParameter("modMensaje");
                String paramsStr = request.getParameter("params");
                
                ResourceBundle mensajesError = null;
                
                if (modulo != null && modulo.equals("def")) {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);
                } else if (modulo != null && modulo.equals("mat")) {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesMatrimonio", currentLocale);
                } else if (modulo != null && modulo.equals("nac")) {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", currentLocale);
                } else {
                    mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                }
                
                if (request.getParameter("error") != null && !request.getParameter("error").isEmpty()) {
                    if (paramsStr == null || paramsStr.trim().isEmpty()) {
                        out.println(mensajesError.getString(request.getParameter("error")));
                    } else {
                        MessageFormat formatter = new MessageFormat("");
                        formatter.setLocale(currentLocale);
                        
                        String [] params = paramsStr.split(",");
                        formatter.applyPattern(mensajesError.getString(request.getParameter("error")));
                        
                        out.println(formatter.format(params));
                    }
                } else if (request.getParameter("errores") != null && !request.getParameter("errores").isEmpty()) {
                    String [] msgs = request.getParameter("errores").split(",");
                    StringBuilder respuesta = new StringBuilder();
                    
                    for (String s: msgs) {
                        respuesta.append(respuesta.length() > 0 ? "@@@@" : "");
                        
                        if (paramsStr == null || paramsStr.trim().isEmpty()) {
                            respuesta.append(mensajesError.getString(s));
                        } else {
                            MessageFormat formatter = new MessageFormat("", currentLocale);
                            
                            String [] params = paramsStr.split(",");
                            formatter.applyPattern(mensajesError.getString(s));
                            
                            respuesta.append(formatter.format(params));
                        }
                    }
                    
                    out.println(respuesta);
                } else {
                    out.println(mensajesError.getString("error.sin.mensaje"));
                }
            }
        } catch (Exception e) {
            out.println("Error al buscar el mensaje de error: " + e.getMessage());
            System.out.println(new Date() + " - SRCW - Error al buscar el mensaje de error: " + e.getMessage());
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
