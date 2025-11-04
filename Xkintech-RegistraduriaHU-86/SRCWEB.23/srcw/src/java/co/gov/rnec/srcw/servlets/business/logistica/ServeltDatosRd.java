/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.logistica;

import co.gov.rnec.srcw.view.logistica.VCrd;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author DYD
 */
public class ServeltDatosRd extends HttpServlet {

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
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            VCrd control = new VCrd();
            /*
             * dependiento del tipo de proceso solicitado llamamos la funcion correspondiente
             * para el registro de RD
             */
            if (request.getParameter("proceso").equals("buscarTipoDocRd")) {
                out.println(control.getTipoDocRdHtml(request.getParameter("nombrediv"), Integer.parseInt(request.getParameter("orden")), request.getParameter("seleccionado")));
            }

            if (request.getParameter("proceso").equals("buscarTipoDocRdSel")) {
                out.println(control.getTipoDocRdSelHtml(request.getParameter("nombrediv"), Integer.parseInt(request.getParameter("orden")), request.getParameter("seleccionado")));
            }

            if (request.getParameter("proceso").equals("buscarDiligencia")) {
                out.println(control.getDiligenciaHtml(request.getParameter("nombrediv"), Integer.parseInt(request.getParameter("orden")), request.getParameter("seleccionado"), request.getSession().getAttribute("tipoOficina").toString()));
            }

            if (request.getParameter("proceso").equals("buscarAntecedente")) {
                out.println(control.getAntecedenteHtml(Integer.parseInt(request.getParameter("orden")), request.getParameter("seleccionado"), request.getParameter("diligencia"), request.getSession().getAttribute("tipoOficina").toString(), request.getParameter("control")));
            }

            /*
             * dependiento del tipo de proceso solicitado llamamos la funcion correspondiente
             * para la modificacion de RD
             */
            if (request.getParameter("proceso").equals("getTipoDocRD")) {
                out.println(control.getTipoDocRd());
            }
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
