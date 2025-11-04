package co.gov.rnec.srcw.servlets.business.defuncion;

import co.gov.rnec.srcw.business.defuncion.ReporteDefuncion;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Date;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * <p>
 * servlet para control de datos recibidos por los formularios de RD
 * </p>
 * Fecha de Creación: <B>23/04/2013</b>
 *
 * @author Leonardo Herrera Rojas
 */
public class RDServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void verificarPeticionRD(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("text/html;charset=iso-8859-1");
        Rd rd = null;
        String msgResultado = "";
        boolean existeDoc = false;
        FormularioValidaciones validacion = null;

        //destino despues de la validación
        String enlace = "reportedefuncion.jsp";
        String primerNombre = "";
        String segundoNombre = "";
        String primerApellido = "";
        String segundoApellido = "";
        Integer particula = 0;
        String sexo = "";

        //variables desde el formulario
        String operacion = request.getParameter("operacion");
        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");
        String claseDocumentoFallecido = request.getParameter("claseDocIdentidadFallecido");
        String documentoFallecido = request.getParameter("numDocIdentidadFallecido") != null
                ? request.getParameter("numDocIdentidadFallecido") : "";
        String codigoOficina = request.getParameter("codigoOficina");
        String camposMostrar = request.getParameter("camposMostrar");
        //--

        //carga de parametros de lenguaje
        Locale currentLocale;
        if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }

        Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
        String usuario = (String) request.getSession(true).getAttribute("login");

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);
        //--
        //validar los diferentes tipos de operacion
        //validacion de formulario de entrada
        if (operacion != null && operacion.equals("V")) {
            ReporteDefuncion reporte = new ReporteDefuncion(o, usuario);
            request.getSession(true).setAttribute("modulo", modulo);
            request.getSession(true).setAttribute("idsubmodulo", modulo);
            request.getSession(true).setAttribute("item", item);
            request.getSession(true).setAttribute("claseDocIdentidadFallecido", claseDocumentoFallecido);
            request.getSession(true).setAttribute("numDocIdentidadFallecido", documentoFallecido);
            request.getSession(true).setAttribute("fechaActual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
            request.getSession(true).setAttribute("camposMostrar", camposMostrar);

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    Integer.parseInt(item), "verificarClaseDoc", claseDocumentoFallecido);

            if (validacion != null) {
                try {
                    String metodo = validacion.getMetodo();
                    if (!metodo.equals("")) {

                        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
                        documentoFallecido = valNumDoc.completarNumDoc(claseDocumentoFallecido, documentoFallecido);

                        rd = reporte.entidadYaEfectuoReporteDocumento(claseDocumentoFallecido, documentoFallecido, codigoOficina);

                        if (rd != null) {
                            segundoNombre = rd.getNombre2Fallecido() == null ? "" : rd.getNombre2Fallecido();
                            segundoApellido = rd.getApellido2Fallecido() == null ? "" : rd.getApellido2Fallecido();

                            enlace = "reportedefuncion.jsp";
                            msgResultado = mensajesError.getString("rd.error.msgYaExisteRegistro");
                            request.getSession(true).setAttribute("mensajeRespuesta", msgResultado
                                    + " clase: " + rd.getClaseDocIdentidadFallecido()
                                    + " Número: " + rd.getNumDocIdentidadFallecido()
                                    + " a nombre de: " + rd.getNombre1Fallecido()
                                    + " " + segundoNombre.replace("'", "\\'")
                                    + " " + rd.getApellido1Fallecido().replace("'", "\\'")
                                    + " " + segundoApellido
                                    + " Grabado el " + DateOperations.getFechaFormateada(rd.getFechaYHoraGrabacion(), "yyyy-MM-dd HH:mm:ss")
                                    + " por " + rd.getUsuario());
                        } else {

                            /*
                             Class[] types = new Class[]{String.class};
                             Method method = reporte.getClass().getMethod(metodo, types);
                             Object object = method.invoke(reporte, documentoFallecido);
                             */
                            Method method = null;
                            Object object = null;
                            String[] metodos = metodo.split(",");
                            Class[] types = new Class[]{String.class};
                            for (String str : metodos) {
                                method = reporte.getClass().getMethod(str, types);
                                object = method.invoke(reporte, documentoFallecido);

                                if (object != null) {
                                    if (object instanceof SircRCNNuip && ((SircRCNNuip) object).getSerial() != null) {
                                        break;
                                    } else if (object instanceof SircRCNNip && ((SircRCNNip) object).getSerial() != null) {
                                        break;
                                    }
                                }
                            }

                            if (object == null) {
                                existeDoc = false;
                            }

                            if (object instanceof Ani) {
                                existeDoc = true;
                                Ani ani = (Ani) object;
                                primerNombre = ani.getANINombre1();
                                segundoNombre = ani.getANINombre2();
                                primerApellido = ani.getANIApellido1();
                                segundoApellido = ani.getANIApellido2();
                                particula = ani.getPARId() != null ? ani.getPARId() : 0;
                                sexo = ani.getANISexo();
                            }

                            if (object instanceof SircTI) {
                                existeDoc = true;
                                SircTI sircTI = (SircTI) object;
                                primerNombre = sircTI.getNombre1();
                                segundoNombre = sircTI.getNombre2();
                                primerApellido = sircTI.getApellido1();
                                segundoApellido = sircTI.getApellido2();
                                particula = 0;
                                sexo = sircTI.getSexo();
                            }

                            if (object instanceof SircRCNNuip) {
                                existeDoc = true;
                                SircRCNNuip sircRCN = (SircRCNNuip) object;
                                primerNombre = sircRCN.getNombre1();
                                segundoNombre = sircRCN.getNombre2();
                                primerApellido = sircRCN.getApellido1();
                                segundoApellido = sircRCN.getApellido2();
                                particula = 0;
                                sexo = sircRCN.getSexo();
                            }

                            if (object instanceof SircRCNNip) {
                                existeDoc = true;
                                SircRCNNip sircRCN = (SircRCNNip) object;
                                primerNombre = sircRCN.getNombre1();
                                segundoNombre = sircRCN.getNombre2();
                                primerApellido = sircRCN.getApellido1();
                                segundoApellido = sircRCN.getApellido2();
                                particula = 0;
                                sexo = sircRCN.getSexo();
                            }

                            if (existeDoc == false) {
                                enlace = "reportedefuncion.jsp";
                                msgResultado = mensajesError.getString("rd.error.MsgDocumentoNoExisteEnlaBD");
                                request.getSession(true).setAttribute("mensajeRespuesta", msgResultado);
                            } else {
                                enlace = "expedirreportedefuncion.jsp";
                                request.getSession(true).setAttribute("primerNombre", primerNombre);
                                request.getSession(true).setAttribute("segundoNombre", segundoNombre);
                                request.getSession(true).setAttribute("primerApellido", primerApellido);
                                request.getSession(true).setAttribute("segundoApellido", segundoApellido);
                                request.getSession(true).setAttribute("particula", particula);
                                request.getSession(true).setAttribute("sexo", sexo);
                            }
                        }
                    } else {
                        enlace = "expedirreportedefuncion.jsp";
                        request.getSession(true).setAttribute("primerNombre", "");
                        request.getSession(true).setAttribute("segundoNombre", "");
                        request.getSession(true).setAttribute("primerApellido", "");
                        request.getSession(true).setAttribute("segundoApellido", "");
                        request.getSession(true).setAttribute("particula", 0);
                        request.getSession(true).setAttribute("sexo", "");
                        RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(enlace));
                        dispatcher.forward(request, response);
                    }

                } catch (Exception e) {
                    System.out.println("Error al validar el reporte de defunción: " + e.getMessage());
                    msgResultado = mensajesError.getString("rd.error.msgErrorFormularioEntrada");
                    request.getSession(true).setAttribute("mensajeRespuesta", msgResultado + e.getMessage());
                    RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(enlace));
                    dispatcher.forward(request, response);
                } finally {
                    RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(enlace));
                    dispatcher.forward(request, response);
                }
            } else {
                System.out.println("Error al validar el reporte de defunción por parametros");
                msgResultado = mensajesError.getString("rd.error.msgErrorFormularioEntrada");
                request.getSession(true).setAttribute("mensajeRespuesta", msgResultado);
                RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(enlace));
                dispatcher.forward(request, response);
            }
        }

        //proceso de grabacion
        if (operacion != null && operacion.equals("G")) {
            prepararDatos(request, response);
        }
    }

    /**
     * Procesa la petición de generar un reporte de defunción.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void prepararDatos(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");

        Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
        String usuario = (String) request.getSession(true).getAttribute("login");

        String enlace = "registrocivildefuncion.jsp";
        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        String claseDocumentoFallecido = request.getParameter("claseDocIdentidadFallecido");

        String documentoFallecido = request.getParameter("numDocIdentidadFallecido");

        try {

            Rd reporte = new Rd();

            NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));

            reporte.setClaseDocIdentidadFallecido(request.getParameter("claseDocIdentidadFallecido"));
            reporte.setCodOficina(request.getParameter("codigoEntidad"));
            reporte.setFechaReporte(DateOperations.getFecha(request.getParameter("fechaReporte"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
            reporte.setNumDocIdentidadFallecido(valNumDoc.completarNumDoc(reporte.getClaseDocIdentidadFallecido(), request.getParameter("numDocIdentidadFallecido")));
            reporte.setNombre1Fallecido(request.getParameter("nombreFallecido1").toUpperCase());
            reporte.setNombre2Fallecido(request.getParameter("nombreFallecido2").toUpperCase());
            reporte.setApellido1Fallecido(request.getParameter("apellidoFallecido1").toUpperCase());
            reporte.setApellido2Fallecido(request.getParameter("apellidoFallecido2").toUpperCase());
            reporte.setParticulaFallecido(request.getParameter("particulaFallecido") != null
                    && !request.getParameter("particulaFallecido").isEmpty() ? request.getParameter("particulaFallecido") : "0");
            reporte.setSexo(request.getParameter("sexoFallecido"));
            reporte.setFechaDefuncion(DateOperations.getFecha(request.getParameter("fechaDefuncion"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
            reporte.setHoraDefuncion(DateOperations.getFecha("0000-00-00 " + request.getParameter("horaDefuncion") + ":00", DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
            Pais pais = new Pais(Integer.parseInt(request.getParameter("paisDefuncion") != null
                    && !request.getParameter("paisDefuncion").isEmpty() ? request.getParameter("paisDefuncion") : "0"));
            reporte.setPaisDefuncion(pais);
            Depto depto = new Depto(Short.parseShort(request.getParameter("departamentoDefuncion") != null
                    && !request.getParameter("departamentoDefuncion").isEmpty() ? request.getParameter("departamentoDefuncion") : "0"));
            reporte.setDeptoDefuncion(depto);
            if (request.getParameter("municipioDefuncion") != null && !request.getParameter("municipioDefuncion").isEmpty()) {
                JpaGenericController<Mpio> dao = new JpaGenericController<Mpio>(Mpio.class, JpaGenericController.SRCW);
                Mpio mpio = dao.find("Mpio.findByCodMpio", new String[]{"codMpio"}, Integer.parseInt(request.getParameter("municipioDefuncion")));
                reporte.setMpioDefuncion(mpio);
            }

            if (request.getParameter("corregimientoDefuncion") != null && !request.getParameter("corregimientoDefuncion").isEmpty() && !request.getParameter("corregimientoDefuncion").equals("0")) {
                Correg correg = new Correg(Integer.parseInt(request.getParameter("corregimientoDefuncion")));
                reporte.setCorregDefuncion(correg);
            }

            if (request.getParameter("serial") != null && !request.getParameter("serial").isEmpty()) {
                reporte.setSerialEntidad(request.getParameter("serial"));
                reporte.setDiligencia(request.getParameter("diligenciaFun"));
                reporte.setFechaDiligencia(DateOperations.getFecha(request.getParameter("fechaDiligenciaFun"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                reporte.setDocAntecedente(request.getParameter("antecedentefun"));
                reporte.setFechaAntecedente(DateOperations.getFecha(request.getParameter("fechaAntecedenteFun"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                reporte.setNumAntecedente(request.getParameter("numeroAntecedenteFun"));
            }

            if (request.getParameter("diligenciaFis") != null && !request.getParameter("diligenciaFis").isEmpty()) {
                reporte.setDiligencia(request.getParameter("diligenciaFis"));
                reporte.setFechaDiligencia(DateOperations.getFecha(request.getParameter("fechaDiligenciaFis"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                reporte.setDocAntecedente(request.getParameter("antecedentefis"));
                reporte.setFechaAntecedente(DateOperations.getFecha(request.getParameter("fechaAntecedenteFis"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                reporte.setNumAntecedente(request.getParameter("numeroAntecedenteFis"));
                reporte.setFechaCerMedicoSentencia(DateOperations.getFecha(request.getParameter("fechaCertificadoFis"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                reporte.setCerMedicoSentencia(request.getParameter("certificadoMedicoFis"));
            }

            if (request.getParameter("fechaCertificadoCli") != null && !request.getParameter("fechaCertificadoCli").isEmpty()) {
                reporte.setFechaAntecedente(DateOperations.getFecha(request.getParameter("fechaCertificadoCli"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                reporte.setNumAntecedente(request.getParameter("certificadoMedicoCli"));
                reporte.setDiligencia("D7");
                reporte.setDocAntecedente("CM");
            }

            reporte.setTipoEventoRCx("CR");
            Estados estado = new Estados("GR");

            reporte.setEstadoProceso(estado);
            reporte.setInconsistenciaNombres(Boolean.parseBoolean(request.getParameter("inconsistenciaNombres")));
            reporte.setInconsistenciaSexo(Boolean.parseBoolean(request.getParameter("inconsistenciaSexo")));
            reporte.setInconsistenciaFechaCertificado(Boolean.parseBoolean(request.getParameter("inconsistenciaFechaCertificado")));
            reporte.setInconsistenciaFechaSentencia(Boolean.parseBoolean(request.getParameter("inconsistenciaFechaSentencia")));
            reporte.setInconsistenciaFechaDiligencia(Boolean.parseBoolean(request.getParameter("inconsistenciaFechaDiligencia")));

            reporte.setFechaYHoraGrabacion(new Date());
            reporte.setUsuario(request.getSession().getAttribute("login").toString());

            String ipAddress = request.getHeader("X-FORWARDED-FOR");
            if (ipAddress == null) {
                ipAddress = request.getRemoteAddr();
            }

            reporte.setIpUsuario(ipAddress);

            //
            ReporteDefuncion rd = new ReporteDefuncion(o, usuario);

            if (rd.grabarRD(reporte)) {

                enlace = "reportedefuncion.jsp";
                request.getSession(true).setAttribute("mensajeRespuesta", "Informacion grabada correctamente");
                request.getSession(true).setAttribute("modulo", modulo);
                request.getSession(true).setAttribute("idsubmodulo", modulo);
                request.getSession(true).setAttribute("item", item);
            } else {
                enlace = "expedirreportedefuncion.jsp";
                request.getSession(true).setAttribute("mensajeRespuesta", rd.getMsgString());
                request.getSession(true).setAttribute("modulo", modulo);
                request.getSession(true).setAttribute("idsubmodulo", modulo);
                request.getSession(true).setAttribute("item", item);
                request.getSession(true).setAttribute("claseDocIdentidadFallecido", claseDocumentoFallecido);
                request.getSession(true).setAttribute("numDocIdentidadFallecido", documentoFallecido);
                request.getSession(true).setAttribute("fechaActual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));

            }
        } catch (Exception e) {
            e.printStackTrace();
            enlace = "expedirreportedefuncion.jsp";
            request.getSession(true).setAttribute("mensajeRespuesta", "Error al grabar el reporte de defunción: " + e.getMessage());
            request.getSession(true).setAttribute("modulo", modulo);
            request.getSession(true).setAttribute("idsubmodulo", modulo);
            request.getSession(true).setAttribute("item", item);

            request.getSession(true).setAttribute("claseDocIdentidadFallecido", claseDocumentoFallecido);
            request.getSession(true).setAttribute("numDocIdentidadFallecido", documentoFallecido);
            request.getSession(true).setAttribute("fechaActual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));

        } finally {
            RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(enlace));
            dispatcher.forward(request, response);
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
        verificarPeticionRD(request, response);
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
        verificarPeticionRD(request, response);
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
