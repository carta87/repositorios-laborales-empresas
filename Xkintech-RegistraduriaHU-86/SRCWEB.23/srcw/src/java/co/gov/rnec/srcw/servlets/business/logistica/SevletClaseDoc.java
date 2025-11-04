/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.logistica;

import co.gov.rnec.srcw.view.logistica.VCClaseDoc;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * Usado para consultar las clases de documentos a usar en por un implicado en
 * un formulario.
 * <br>
 * Fecha de Creación: 26/04/2013
 * Fecha Modificacion: 18/01/2016 Sergio Andres Reyes Lopez
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class SevletClaseDoc extends HttpServlet {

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
        response.setContentType("text/html;charset=iso-8859-1");
        PrintWriter out = response.getWriter();
        VCClaseDoc claseDoc = new VCClaseDoc();

        try {
            if (request.getSession(true).getAttribute("login") != null) {
                if (request.getParameter("campos") != null) {
                    String cmps = request.getParameter("campos");
                    String[] campos = (cmps != null ? cmps.split(",") : null);
                    String json = claseDoc.getClaseDocFormulario(request.getParameter("item"), campos,request);
                    out.print(json);
                } else {
                    String datos;
                    datos = claseDoc.validarNumDocClaseMax(request.getParameter("clasedoc"), request.getParameter("numdoc"));
                    out.print(datos);
                }
            } else {
                response.sendRedirect("index.jsp");
            }
        } catch (Exception e) {
            System.out.println(new Date() + " - SRCW - Error al buscar las clases de documento: " + e.getMessage());
        } finally {
            out.close();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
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