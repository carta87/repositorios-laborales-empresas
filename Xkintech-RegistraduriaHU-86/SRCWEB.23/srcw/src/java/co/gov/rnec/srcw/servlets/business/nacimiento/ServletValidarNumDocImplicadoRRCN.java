/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.nacimiento;

import co.gov.rnec.srcw.business.nacimiento.CtrlReemplazoRCN;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * <p>
 * Servlet de control para validar los documentos de identidad de los implicados en el CU Reemplazo Serial RCN.
 * <br>
 * Fecha de Creación: 24/07/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class ServletValidarNumDocImplicadoRRCN extends HttpServlet {
    
    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     *
     * Modificado: Incluir una validación especial el numero de identtodad del
     * inscrito cuando el reemplazo sea por cambio de sexo o corrección de fecha
     * de nacimiento
     * 
     * Leonardo Herrera Rojas - 31-10-2019
     * 
	 * HU-41
     * Modificado: Se incluye una validación especial para validar la existencia 
     * de un inscrito cuando se carga la pagina (reemplazorcn.jsp)
     * 
     * Luis Ocampo - 14-02-2023
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");
        PrintWriter out = response.getWriter();
        
        Locale currentLocale = new Locale("ES");
        
        int error = 1;
        
        try {
            HttpSession sesion = request.getSession(false);
            
            if (null == sesion 
                    || sesion.getAttribute("login") == null 
                    || sesion.getAttribute("login").toString().isEmpty()) {
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                error = 2;
                throw new Exception(mensajesError.getString("sesion.error.invalida"));
            }
            
            if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(sesion.getAttribute("language").toString());
            }
            
            Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
            String usuario = (String) sesion.getAttribute("login");
            
            String implicado = request.getParameter("implicado");
            String particulaBase = (String) sesion.getAttribute("particula-sv");
            String validacionVigencia = request.getParameter("validacionVigencia");
            
            CtrlReemplazoRCN controlReemplazo = new CtrlReemplazoRCN(currentLocale, particulaBase, o, usuario);

            if (implicado == null || implicado.isEmpty()) {
                if (validacionVigencia != null) {
                    if(validacionVigencia.equals("1")){
                        //Se valida la existencia del inscrito en ANI como vigencia de documento.
                        out.print(controlReemplazo.validarVigencia(request.getParameter("numDoc"),
                                request.getParameter("fechaNac") != null ? DateOperations.getFecha(request.getParameter("fechaNac"), DateOperations.DATE_FORMAT_DD_MM_YYYY) : null,
                                Integer.parseInt(request.getParameter("item"))));
                    }
                }else{
                    //Se valida el inscrito.
                    out.print(controlReemplazo.validarDocumentoInscrito(sesion,
                                request.getParameter("numDoc"), 
                                request.getParameter("fechaNac") != null ? DateOperations.getFecha(request.getParameter("fechaNac"), DateOperations.DATE_FORMAT_DD_MM_YYYY) : null, 
                            o, false));
                }
            } else if (implicado.equals("I")) {
                //Se valida el inscrito para cambio de sexo o correcion de fecha de nacimiento.
                out.print(controlReemplazo.validarDocumentoInscrito(sesion,
                        request.getParameter("numDoc"), null, o, true));
            } else if (implicado.equals("D")) {
                out.print(controlReemplazo.validarDocumentoDeclarante(request.getParameter("numDoc"), 
                            request.getParameter("claseDoc"), 
                            Integer.parseInt(request.getParameter("item"))));
            } else if (implicado.equals("P") || implicado.equals("M")) {
                out.print(controlReemplazo.validarDocumentoPadres(implicado.charAt(0), 
                            request.getParameter("numDoc"), request.getParameter("claseDoc"), 
                            Integer.parseInt(request.getParameter("item")), sesion));
            } else if (implicado.equals("T1") || implicado.equals("T2")) {
                out.print(controlReemplazo.validarDocumentoTestigos(implicado, 
                            request.getParameter("numDoc"), request.getParameter("claseDoc"), 
                            Integer.parseInt(request.getParameter("item"))));
            } else {
                ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                out.println(mensajesError.getString("rrcm.val.error.implicado.noexiste"));
            }
        } catch (Exception e) {
            Logger.getLogger(ServletValidarNumDocImplicadoRRCN.class.getName()).log(Level.SEVERE, null, e);
            
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            out.print("{\"e\":" + error + ",\"msg\":\"" + mensajesError.getString("error.validar.numdoc") 
                    + ":" + e.getMessage() + "\",\"data\":\"\"}");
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
        return "Valida los documentos de identidad de los implicados en un reemplazo de serial RCN.";
    }// </editor-fold>
}
