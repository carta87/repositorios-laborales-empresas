/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.logistica;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.servlets.*;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.util.Objects;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * <p>
 * Servlet usado para validar el perfil del usuario para la habilitacion del campo de oficina que autoriza
 * registro civil de nacimiento y defuncion
 * <br>
 * Fecha de Creación: 18/01/2016
 * </p>
 * @author Sergio Reyes
 */
public class ServletValidacionOfAutoriza extends HttpServlet {
    
    /**
     * Constante con el id del tipo de perfil funcionarios clinicas y hospitales
     * en la tabla {@code SIRCANI.SGR_PERFIL}
     */
    private static final String FUNCIONARIOS_CLINICAS_HOSPITALES = 
            PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain;charset=iso-8859-1");
        PrintWriter out = response.getWriter();
        String operaciones = null;
        try {
            HttpSession sesion = request.getSession();
            SgrUsuario usuario = (SgrUsuario) sesion.getAttribute("usuario");
            String perfil = Utilidades.getPerfil(usuario, request.getParameter("item"));
            operaciones = (String) request.getParameter("val");
            
            if (operaciones != null && operaciones.equals("O")) {
                Object od = sesion.getAttribute("codOficinaAutoriza");
                if (perfil.equals(FUNCIONARIOS_CLINICAS_HOSPITALES)) {
                    if (od == null || od.toString().equals("")) {
                        out.print("A");
                    }
                }
            } else if (operaciones != null && operaciones.equals("DE")) {
                Object od = sesion.getAttribute("codOficinaAutorizaD");
                if (perfil.equals(FUNCIONARIOS_CLINICAS_HOSPITALES)) {
                    if (od == null || od.toString().equals("")) {
                        out.print("A");
                    }
                }
            } else {
                if (perfil.equals(FUNCIONARIOS_CLINICAS_HOSPITALES)) {
                    out.print("H");
                } else {
                    out.print("D");
                }

            }
        } finally {
            out.close();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods.">
    /**
     * Handles the HTTP <code>GET</code> method.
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
     * Handles the HTTP <code>POST</code> method.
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
