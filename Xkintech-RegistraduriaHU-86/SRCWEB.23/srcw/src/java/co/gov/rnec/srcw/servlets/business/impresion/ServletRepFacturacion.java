/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.impresion;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.model.InfReporteFacturacion;
import co.gov.rnec.srcw.model.ani.Recepcionconveniotapa;
import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRExporter;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import java.util.Map;
import java.util.HashMap;
import net.sf.jasperreports.engine.JREmptyDataSource;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import org.apache.commons.lang3.text.translate.UnicodeEscaper; 

/**
 * <p>
 * Servlet usado para capturar la información a validar pata la generación del
 * reporte de facturación
 * <br>
 * Fecha de Creación: 18/09/2013
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
public class ServletRepFacturacion extends HttpServlet {

    /**
     * Solicitudes a través de HTTP
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException si ocurre un error en el servlet
     * @throws IOException  si ocurre un error I/O
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String msgResultado = "";


        //variables desde el formulario
        String operacion = request.getParameter("operacion");
        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        //carga de parametros de lenguaje
        Locale currentLocale;
        if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(currentLocale);

        if (operacion != null) {
            //Operaciones de calidacion de los dos primeros pasos del procesos
            if (operacion.equals("VL-1")) {
                PrintWriter salida = response.getWriter();
                salida.println(getInfReporteFacturacion());
            }
            //Guardar datos y lanzar proceso de reporte y envio de correo
            if (operacion.equals("VL-2")) {
                actualizar(request, response);
            }
        }
    }

    /**
     * <p>Buscar información para el reporte en la tabla
     * infreportefacturacion.</p>
     *
     * @return Un objeto String con la información de la tabla
     */
    public String getInfReporteFacturacion() {
        List<InfReporteFacturacion> darosReporte = null;

        StringBuilder json = new StringBuilder("");
        JpaGenericController<InfReporteFacturacion> daoValidaciones =
                new JpaGenericController<InfReporteFacturacion>(InfReporteFacturacion.class, JpaGenericController.SRCW);

        darosReporte = daoValidaciones.findEntities();

        if (darosReporte != null) {
            json = new StringBuilder("{\"datos\":[");
            json.append("{\"id\":\"").append(darosReporte.get(0).getId()).append("\",");
            json.append("\"CodigoOficio\":\"").append(darosReporte.get(0).getCodigoOficio()).append("\",");
            json.append("\"asunto\":\"").append(darosReporte.get(0).getAsunto()).append("\",");
            json.append("\"parrafoUno\":\"").append(darosReporte.get(0).getParrafoUno()).append("\",");
            json.append("\"parrafoDos\":\"").append(darosReporte.get(0).getParrafoDos()).append("\",");
            json.append("\"directorFinanciero\":\"").append(darosReporte.get(0).getDirectorFinanciero()).append("\",");
            json.append("\"tipoNombramientoDirFinanciero\":\"").append(darosReporte.get(0).getTipoNombramientoDirFinanciero()).append("\",");
            json.append("\"correoDirFinanciero\":\"").append(darosReporte.get(0).getCorreoDirFinanciero()).append("\",");
            json.append("\"directorIdentificacion\":\"").append(darosReporte.get(0).getDirectorIdentificacion()).append("\",");
            json.append("\"tipoNombramientoDirIdentificacion\":\"").append(darosReporte.get(0).getTipoNombramientoDirIdentificacion()).append("\",");
            json.append("\"correoDirIdentificacion\":\"").append(darosReporte.get(0).getCorreoDirIdentificacion()).append("\",");
            json.append("\"coordinadorSoporteTecnico\":\"").append(darosReporte.get(0).getCoordinadorSoporteTecnico()).append("\",");
            json.append("\"tipoNombramientoSoporte\":\"").append(darosReporte.get(0).getTipoNombramientoSoporte()).append("\",");
            json.append("\"correoSoporte\":\"").append(darosReporte.get(0).getCorreoSoporte()).append("\"}");
            json.append("]}");
        }
            UnicodeEscaper escaper = UnicodeEscaper.above(127);
            String textoUnicode = escaper.translate(json.toString());
            return textoUnicode;
    }

    /**
     * Preparar y actualizar información
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException si ocurre un error en el servlet
     * @throws IOException  si ocurre un error I/O
     */
    protected void actualizar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");
        
         //carga de parametros de lenguaje
        Locale currentLocale;
        if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(currentLocale);

        InfReporteFacturacion datosReporte = new InfReporteFacturacion();
        if (request.getParameter("id") == "") {
            datosReporte.setId(Long.parseLong("1"));
        } else {
            datosReporte.setId(Long.parseLong(request.getParameter("id")));
        }

        datosReporte.setCodigoOficio(request.getParameter("CodigoOficio"));
        datosReporte.setAsunto(request.getParameter("asunto"));
        datosReporte.setParrafoUno(request.getParameter("parrafoUno"));
        datosReporte.setParrafoDos(request.getParameter("parrafoDos"));
        datosReporte.setDirectorFinanciero(request.getParameter("directorFinanciero"));
        datosReporte.setTipoNombramientoDirFinanciero(request.getParameter("tipoNombramientoDirFinanciero"));
        datosReporte.setCorreoDirFinanciero(request.getParameter("correoDirFinanciero"));
        datosReporte.setDirectorIdentificacion(request.getParameter("directorIdentificacion"));
        datosReporte.setTipoNombramientoDirIdentificacion(request.getParameter("tipoNombramientoDirIdentificacion"));
        datosReporte.setCorreoDirIdentificacion(request.getParameter("correoDirIdentificacion"));
        datosReporte.setCoordinadorSoporteTecnico(request.getParameter("coordinadorSoporteTecnico"));
        datosReporte.setTipoNombramientoSoporte(request.getParameter("tipoNombramientoSoporte"));
        datosReporte.setCorreoSoporte(request.getParameter("correoSoporte"));

        JpaGenericController jpaInfReporteFacturacion = new JpaGenericController(InfReporteFacturacion.class, JpaGenericController.SRCW);
        String charset = "iso-8859-1";
        String msgResultado = "";
        try {
            jpaInfReporteFacturacion.edit(datosReporte, datosReporte.getId());
            msgResultado = mensajesError.getString("repfac.label.finok");
        } catch (Exception ex) {
            msgResultado = mensajesError.getString("repfac.label.finko");
        } finally {
            String enlace = "reportefacturacion.jsp"
                    + "?modulo=%s"
                    + "&item=%s"
                    + "&mensajeRespuesta=%s";
            String link = String.format(enlace,
                    URLEncoder.encode(modulo, charset),
                    URLEncoder.encode(item, charset),
                    URLEncoder.encode(msgResultado, charset));
            RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
            dispatcher.forward(request, response);
        }

    }

   
    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Manejo de solicitudes  HTTP
     * <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException si ocurre un error en el servlet
     * @throws IOException  si ocurre un error I/O
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Manejo de solicitudes  HTTP
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException si ocurre un error en el servlet
     * @throws IOException  si ocurre un error I/O
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Devuelve una breve descripción del servlet.
     *
     * @return una cadena que contiene la descripción del servlet
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>
}
