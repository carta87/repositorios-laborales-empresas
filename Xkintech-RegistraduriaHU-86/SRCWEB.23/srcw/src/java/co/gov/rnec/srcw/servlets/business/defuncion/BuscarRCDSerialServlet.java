/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.servlets.business.defuncion;

import co.gov.rnec.srcw.business.defuncion.RegistroCivilDefuncion;
import co.gov.rnec.srcw.view.logistica.VCLocalidad;
import co.gov.rnec.srcw.dataaccess.dao.ani.ParticulaDAO;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Date;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * Servlet usado para la consulta de un registro civil de defunción por serial.
 * <br>
 * Fecha de Creación: 22/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class BuscarRCDSerialServlet extends HttpServlet {
   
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
        
        if (request.getSession(true).getAttribute("login") != null) {
            Locale currentLocale;
            
            if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
            } else {
                currentLocale = new Locale("ES");
            }
            String modulo = request.getParameter("modulo");
            String serial = request.getParameter("serial");
            String charset = "iso-8859-1";
            String redireccion = "";
            String link = "";
            
            try {
                Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
                String usuario = (String) request.getSession(true).getAttribute("login");
                
                RegistroCivilDefuncion registro = new RegistroCivilDefuncion(currentLocale, o, usuario);
                Rcd rcd = registro.rsRcd(serial);
                
                if (rcd != null) {
                    //Partícula
                    ParticulaDAO dao = new ParticulaDAO();
                    Particula particula = null;
                    
                    if (rcd.getParticulaFallecido() != null 
                            && !rcd.getParticulaFallecido().isEmpty() 
                            && rcd.getParticulaFallecido().matches("\\d+")) {
                        particula = dao.buscarParticula(Integer.parseInt(rcd.getParticulaFallecido()));
                    }
                    
                    //Lugar Defunción
                    VCLocalidad loc = new VCLocalidad();
                    Pais pais = rcd.getPaisDefuncion();
                    Depto dpto = rcd.getDeptoDefuncion();
                    Mpio mun = rcd.getMpioDefuncion();
                    Correg corr = rcd.getCorregDefuncion();
                    
                    redireccion = "searchrcdserial.jsp"
                                + "?modulo=%s"
                                + "&serial=%s"
                                + "&claseDoc=%s"
                                + "&numDoc=%s"
                                + "&nombres=%s"
                                + "&fechadef=%s"
                                + "&paisdef=%s"
                                + "&dptodef=%s"
                                + "&mundef=%s"
                                + "&corrdef=%s"
                                + "&existe=%s";
                    
                    link = String.format(redireccion, 
                            URLEncoder.encode(modulo, charset), 
                            URLEncoder.encode(serial, charset), 
                            URLEncoder.encode(rcd.getClaseDocIdentidadFallecido().getClaseDoc() != null ? rcd.getClaseDocIdentidadFallecido().getClaseDoc() : "", charset), 
                            URLEncoder.encode(rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido() : "", charset), 
                            URLEncoder.encode(rcd.getNombre1Fallecido() + 
                                                (rcd.getNombre2Fallecido() != null && !rcd.getNombre2Fallecido().isEmpty() ? " " + rcd.getNombre2Fallecido() : "") + " " +
                                                rcd.getApellido1Fallecido() + 
                                                (particula != null ? " " + particula.getPARDescr() : "") + 
                                                (rcd.getApellido2Fallecido() != null && !rcd.getApellido2Fallecido().isEmpty() ? " " + rcd.getApellido2Fallecido() : ""), charset), 
                            URLEncoder.encode(DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY), charset), 
                            URLEncoder.encode(pais != null ? pais.getDescripcion() : "", charset), 
                            URLEncoder.encode(dpto != null ? dpto.getDescripcion() : "", charset), 
                            URLEncoder.encode(mun != null ? mun.getDescripcion() : "", charset), 
                            URLEncoder.encode(corr != null ? corr.getDescripcion() : "", charset), 
                            URLEncoder.encode("1", charset));
                } else {
                    redireccion = "searchrcdserial.jsp?modulo=%s&serial=%s&mensajeRespuesta=%s&existe=%s";
                    
                    link = String.format(redireccion, 
                            URLEncoder.encode(modulo, charset), 
                            URLEncoder.encode(serial, charset), 
                            URLEncoder.encode("El serial ingresado no existe", charset), 
                            URLEncoder.encode("0", charset));
                }
            } catch (Exception e) {
                redireccion = "searchrcdserial.jsp?modulo=%s&serial=%s&mensajeRespuesta=%s&existe=%s";
                
                link = String.format(redireccion, 
                        URLEncoder.encode(modulo, charset), 
                        URLEncoder.encode(serial, charset), 
                        URLEncoder.encode("Error al consultar el serial: " + e.getMessage(), charset), 
                        URLEncoder.encode("0", charset));
                
                System.out.println(new Date() + " - Error al consultar el serial: " + e.getMessage());
            } finally {
                response.sendRedirect(response.encodeRedirectURL(link));
            }
        } else {
            response.sendRedirect("index.jsp");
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
