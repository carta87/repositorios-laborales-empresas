/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.servlets.business.ani;

import co.gov.rnec.srcw.dataaccess.dao.ani.AniDao;
import co.gov.rnec.srcw.model.ani.Ani;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * Servlet para realizar la consulta de una cédula.
 * <br>
 * Fecha de Creación: 22/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class SearchNuipServlet extends HttpServlet {
   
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
        
        String modulo = request.getParameter("modulo");
        String nuip = request.getParameter("nuip");
        
        String charset = "iso-8859-1";
        String redireccion = "";
        String link = "";
        
        try {
            AniDao dao = new AniDao();
            Ani ani = dao.buscarNuip(Long.parseLong(nuip));
            
            if (ani != null) {
                redireccion = "searchnuip.jsp"
                            + "?modulo=%s"
                            + "&nuip=%s"
                            + "&nombres=%s"
                            + "&vigencia=%s"
                            + "&lugarexp=%s"
                            + "&fechexp=%s"
                            + "&existe=%s";
                
                link = String.format(redireccion, 
                        URLEncoder.encode(modulo, charset), 
                        URLEncoder.encode(nuip, charset), 
                        URLEncoder.encode(ani.getNombreCompleto(), charset), 
                        URLEncoder.encode(ani.getVigencia().getVIGDescr(), charset), 
                        URLEncoder.encode(ani.getLugarExpedicion().getLOCDescr(), charset), 
                        URLEncoder.encode(ani.getAniFchExpedicion(), charset),
                        URLEncoder.encode("1", charset));
            } else {
                redireccion = "searchnuip.jsp?modulo=%s&nuip=%s&mensajeRespuesta=%s&existe=%s";
                
                link = String.format(redireccion, 
                        URLEncoder.encode(modulo, charset), 
                        URLEncoder.encode(nuip, charset), 
                        URLEncoder.encode("El nuip ingresado no existe", charset), 
                        URLEncoder.encode("0", charset));
            }
        } catch (Exception e) {
            redireccion = "searchnuip.jsp?modulo=%s&nuip=%s&mensajeRespuesta=%s&existe=%s";
            
            link = String.format(redireccion, 
                    URLEncoder.encode(modulo, charset), 
                    URLEncoder.encode(nuip, charset), 
                    URLEncoder.encode("Error al consultar el nuip: " + e.getMessage(), charset), 
                    URLEncoder.encode("0", charset));
            
            System.out.println(new Date() + " - Error al consultar el nuip: " + e.getMessage());
        } finally {
            response.sendRedirect(response.encodeRedirectURL(link));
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
